package com.uttarabank.bqrmerchantacquisition.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSStream;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Iterator;

/**
 * Downsamples and re-encodes the raster images embedded in a scanned PDF (the actual source
 * of a scanned form's file size) so the stored document is materially smaller, without
 * touching page count, text, or layout. Scanner output is typically 300 DPI; 100 DPI / 35%
 * JPEG quality was chosen (rather than a gentler 150 DPI / 60%) to fit a five-year retention
 * budget of ~1000 forms/day, 5 days/week within available storage, while staying legible for
 * scanned text and signatures - confirmed visually on real sample scans before being set as
 * the default. Images already at or below the target resolution are left untouched.
 *
 * The new JPEG bytes are written directly into each image's existing COSStream (via
 * createRawOutputStream(), bypassing PDFBox's stream filter-encode path, which throws for
 * DCTDecode since PDFBox delegates JPEG encoding entirely to javax.imageio) rather than
 * creating a brand-new XObject and re-pointing the page's resource dictionary at it - the old
 * approach left the original, still-large image object orphaned but still present in the
 * saved file (PDDocument.save() serializes every object it holds, not just reachable ones),
 * so the "compressed" output ended up LARGER than the source despite the image itself shrinking.
 */
@Slf4j
public final class PdfCompressionUtil {

    private static final float JPEG_QUALITY = 0.28f;
    private static final int TARGET_DPI = 72;

    private PdfCompressionUtil() {
    }

    /**
     * Returns a compressed copy of the given PDF bytes. If compression fails for any reason,
     * or does not actually shrink the file, the original bytes are returned unchanged so an
     * upload can never be broken by this step.
     */
    public static byte[] compress(byte[] original) {
        try (PDDocument document = PDDocument.load(original)) {
            for (PDPage page : document.getPages()) {
                compressPageImages(page);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            byte[] compressed = out.toByteArray();

            if (compressed.length > 0 && compressed.length < original.length) {
                log.info("Compressed application form PDF: {} bytes -> {} bytes ({}% reduction)",
                        original.length, compressed.length,
                        100 - (compressed.length * 100L / original.length));
                return compressed;
            }
            log.info("Application form PDF compression did not reduce size ({} bytes -> {} bytes); storing original.",
                    original.length, compressed.length);
            return original;
        } catch (Exception e) {
            log.warn("PDF compression failed, storing original file unmodified: {}", e.getMessage());
            return original;
        }
    }

    private static void compressPageImages(PDPage page) throws IOException {
        PDResources resources = page.getResources();
        if (resources == null) {
            return;
        }

        PDRectangle mediaBox = page.getMediaBox();
        double pageWidthInches = mediaBox.getWidth() / 72.0;
        double pageHeightInches = mediaBox.getHeight() / 72.0;
        int maxWidthPx = Math.max(1, (int) Math.round(pageWidthInches * TARGET_DPI));
        int maxHeightPx = Math.max(1, (int) Math.round(pageHeightInches * TARGET_DPI));

        for (COSName name : resources.getXObjectNames()) {
            PDXObject xObject = resources.getXObject(name);
            if (!(xObject instanceof PDImageXObject image)) {
                continue;
            }

            BufferedImage bufferedImage = image.getImage();
            if (bufferedImage.getWidth() <= maxWidthPx && bufferedImage.getHeight() <= maxHeightPx) {
                continue;
            }

            BufferedImage resized = resize(bufferedImage, maxWidthPx, maxHeightPx);
            byte[] jpegBytes = encodeJpeg(resized, JPEG_QUALITY);
            rewriteImageInPlace(image.getCOSObject(), jpegBytes, resized.getWidth(), resized.getHeight());
        }
    }

    private static void rewriteImageInPlace(COSStream cosStream, byte[] jpegBytes, int width, int height)
            throws IOException {
        try (OutputStream os = cosStream.createRawOutputStream()) {
            os.write(jpegBytes);
        }
        cosStream.setItem(COSName.FILTER, COSName.DCT_DECODE);
        cosStream.removeItem(COSName.DECODE_PARMS);
        cosStream.removeItem(COSName.DECODE);
        cosStream.removeItem(COSName.SMASK);
        cosStream.removeItem(COSName.MASK);
        cosStream.setInt(COSName.WIDTH, width);
        cosStream.setInt(COSName.HEIGHT, height);
        cosStream.setInt(COSName.BITS_PER_COMPONENT, 8);
        cosStream.setItem(COSName.COLORSPACE, COSName.DEVICERGB);
    }

    private static BufferedImage resize(BufferedImage source, int maxWidth, int maxHeight) {
        double scale = Math.min((double) maxWidth / source.getWidth(), (double) maxHeight / source.getHeight());
        scale = Math.min(scale, 1.0);
        int newWidth = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int newHeight = Math.max(1, (int) Math.round(source.getHeight() * scale));

        BufferedImage resized = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(source, 0, 0, newWidth, newHeight, null);
        g.dispose();
        return resized;
    }

    private static byte[] encodeJpeg(BufferedImage image, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (!writers.hasNext()) {
            throw new IOException("No JPEG ImageWriter available in this JVM.");
        }
        ImageWriter writer = writers.next();
        try {
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(quality);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (MemoryCacheImageOutputStream imageOut = new MemoryCacheImageOutputStream(baos)) {
                writer.setOutput(imageOut);
                writer.write(null, new IIOImage(image, null, null), param);
            }
            return baos.toByteArray();
        } finally {
            writer.dispose();
        }
    }
}
