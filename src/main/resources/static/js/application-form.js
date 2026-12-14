/**
 * POS Management System - Application Form Scripts
 * 
 * Handles:
 * - Dynamic Terminals management (add, remove, render)
 * - Searchable Terminal MCC dropdown
 * - PDF Upload real-time progress, 500KB validation, and remove/cancel
 * - Settlement Account branch code prefix and suffix binding
 * - Form submission validation and double-submission protection
 */

// Global State
let MCC_CODES = [];
let MCC_MAP = {};
let BUSINESS_TYPES = [];
let MERCHANT_TYPES = [];
let DISTRICTS = [];
let PAYMENT_MODES = [];
let BRANCHES = [];
let OUTLET_LOCATIONS = [{ name: 'Urban' }, { name: 'Rural' }];
let SPACE_OWNERSHIPS = [{ name: 'Owned' }, { name: 'Rented' }];
let OTHER_BANK_POS_OPTIONS = [{ name: 'No' }, { name: 'Yes' }];
let terminals = [];
let isFormSubmitting = false;
let lastSyncedBusinessMcc = '';
let bulkMccManuallyEdited = false;

function normalizeMccCode(raw) {
    if (!raw) return '';
    const trimmed = String(raw).trim();
    if (!trimmed) return '';
    const candidate = trimmed.includes(' - ') ? trimmed.split(' - ')[0].trim() : trimmed;
    return /^\d{4}$/.test(candidate) ? candidate : '';
}

function formatMccDisplay(code) {
    const clean = normalizeMccCode(code);
    if (!clean) return '';
    return MCC_MAP[clean] ? clean + ' - ' + MCC_MAP[clean] : clean;
}

function getSelectedBusinessMcc() {
    const busHidden = document.getElementById('merchantCategoryCodeHidden');
    const busInput = document.getElementById('businessMccInput');
    const fromHidden = busHidden ? normalizeMccCode(busHidden.value) : '';
    if (fromHidden) return fromHidden;
    if (busInput && busInput.value) {
        const val = busInput.value.trim();
        if (/^\d{4}/.test(val)) {
            const candidate = val.slice(0, 4);
            if (MCC_MAP[candidate]) return candidate;
        }
    }
    return '';
}

function syncBulkMccInput(newCode, prevCode) {
    const cleanNew = normalizeMccCode(newCode);
    const bulkInput = document.getElementById('bulkTerminalMccInput');
    if (!bulkInput || !cleanNew) return;
    const currentBulk = normalizeMccCode(bulkInput.value);
    const shouldSync = !currentBulk || (!bulkMccManuallyEdited && (currentBulk === prevCode || !prevCode));
    if (shouldSync) {
        bulkInput.value = formatMccDisplay(cleanNew) || cleanNew;
        bulkMccManuallyEdited = false;
    }
}

function syncBusinessMccToTerminals(newCode, prevCode) {
    const cleanNew = normalizeMccCode(newCode);
    if (!cleanNew) return;

    syncBulkMccInput(cleanNew, prevCode);

    terminals.forEach((term, index) => {
        if (!term) return;
        const currentMcc = normalizeMccCode(term.mcc);
        const shouldSync = !currentMcc || (!term._mccManuallyEdited && (currentMcc === prevCode || !prevCode));
        if (shouldSync) {
            term.mcc = cleanNew;
            term._mccManuallyEdited = false;
            const termInput = document.getElementById('mccInput_' + index);
            if (termInput) {
                termInput.value = formatMccDisplay(cleanNew);
                if (typeof validateField === 'function') {
                    validateField(termInput);
                }
            }
        }
    });
}

/**
 * Initializes form dependencies from server configuration
 * @param {Object} config - { mccCodes: Array, terminals: Array, userBranchCode: String }
 */
function initApplicationForm(config) {
    config = config || {};

    // 1. Setup MCC Reference List
    MCC_CODES = config.mccCodes || [];
    MCC_MAP = {};
    MCC_CODES.forEach(m => {
        if (m && m.code) {
            MCC_MAP[m.code] = m.categoryName || '';
        }
    });

    BUSINESS_TYPES = config.businessTypes || [];
    MERCHANT_TYPES = config.terminalTypes || [];
    DISTRICTS = config.districts || [];
    PAYMENT_MODES = config.paymentModes || [];
    lastSyncedBusinessMcc = '';

    // Initialize Business MCC display from hidden input
    const busHidden = document.getElementById('merchantCategoryCodeHidden');
    const busInput = document.getElementById('businessMccInput');
    if (busHidden && busInput) {
        if (busHidden.value) {
            const raw = busHidden.value.trim();
            const code = normalizeMccCode(raw) || (raw.includes(' - ') ? raw.split(' - ')[0].trim() : raw);
            busHidden.value = code;
            busInput.value = formatMccDisplay(code) || (code + (MCC_MAP[code] ? ' - ' + MCC_MAP[code] : ''));
            lastSyncedBusinessMcc = normalizeMccCode(code);
        }
        busInput.addEventListener('blur', function() {
            const prevCode = lastSyncedBusinessMcc;
            const val = this.value.trim();
            if (/^\d{4}/.test(val)) {
                const code = val.slice(0, 4);
                busHidden.value = code;
                if (MCC_MAP[code]) {
                    this.value = formatMccDisplay(code);
                    syncBusinessMccToTerminals(code, prevCode);
                    lastSyncedBusinessMcc = code;
                }
            } else if (!val) {
                busHidden.value = '';
                lastSyncedBusinessMcc = '';
            }
        });
    }
    BRANCHES = (config.branches || []).map(b => ({
        id: b.id,
        branchName: b.branchName || '',
        branchCode: b.branchCode || '',
        displayName: (b.branchName || '') + (b.branchCode ? ' (' + b.branchCode + ')' : '')
    }));

    // 2. Initialize Terminals List (defaulting empty MCCs from Business Merchant Category Code)
    const initialBusinessMcc = getSelectedBusinessMcc();
    if (config.terminals && Array.isArray(config.terminals) && config.terminals.length > 0) {
        terminals = config.terminals.map(t => {
            const existingMcc = normalizeMccCode(t && t.mcc);
            const resolvedMcc = existingMcc || initialBusinessMcc;
            return {
                ...t,
                mcc: resolvedMcc,
                _mccManuallyEdited: Boolean(existingMcc && initialBusinessMcc && existingMcc !== initialBusinessMcc)
            };
        });
    } else {
        terminals = [
            {
                id: null,
                terminalName: '',
                mcc: initialBusinessMcc,
                terminalMobileNo: '',
                location: '',
                _mccManuallyEdited: false
            }
        ];
    }

    // 3. Auto-fill date if empty (on create page)
    const dateInput = document.querySelector('input[type="date"]');
    if (dateInput && !dateInput.value) {
        const today = new Date().toISOString().split('T')[0];
        dateInput.value = today;
    }

    // 4. Render terminals & pre-populate bulk MCC input
    bulkMccManuallyEdited = false;
    if (initialBusinessMcc) {
        syncBulkMccInput(initialBusinessMcc, '');
    }
    renderTerminals();

    // 5. Setup Branch Code Addon
    setupBranchCodeAddon(config.userBranchCode || '----');

    // 6. Prefill Settlement Account Suffix (for edit and validation error reload mode)
    prefillSettlementAccountSuffix();

    // 7. Prefill District Display Name and ID
    const districtHidden = document.getElementById('districtIdHidden');
    const districtInput = document.getElementById('districtInput');
    if (districtHidden && districtInput) {
        if (districtHidden.value && !districtInput.value) {
            const foundDistrict = DISTRICTS.find(d => String(d.id) === String(districtHidden.value));
            if (foundDistrict) {
                districtInput.value = foundDistrict.districtName || '';
            }
        } else if (districtInput.value && (!districtHidden.value || districtHidden.value === '0')) {
            const foundDistrict = DISTRICTS.find(d => (d.districtName || '').trim().toLowerCase() === districtInput.value.trim().toLowerCase());
            if (foundDistrict) {
                districtHidden.value = foundDistrict.id;
            }
        }
    }

    // 7.1 Prefill Branch Display Name and ID
    const branchHidden = document.getElementById('branchIdHidden');
    const branchInput = document.getElementById('branchInput');
    if (branchHidden && branchInput) {
        if (branchHidden.value && !branchInput.value) {
            const foundBranch = BRANCHES.find(b => String(b.id) === String(branchHidden.value));
            if (foundBranch) {
                branchInput.value = foundBranch.displayName;
            }
        } else if (branchInput.value && (!branchHidden.value || branchHidden.value === '0')) {
            const foundBranch = BRANCHES.find(b => (b.displayName || '').trim().toLowerCase() === branchInput.value.trim().toLowerCase()
                || (b.branchName || '').trim().toLowerCase() === branchInput.value.trim().toLowerCase()
                || (b.branchCode && branchInput.value.includes(b.branchCode)));
            if (foundBranch) {
                branchHidden.value = foundBranch.id;
            }
        }
    }

    // 8. Setup Real-time Validation (Blur & Input checking with green/red states)
    setupRealtimeValidation();

    // 9. Setup Payment Method change handler & initialize IBFT fields state
    const paymentMethodInput = document.getElementById('paymentMethodInput');
    if (paymentMethodInput) {
        paymentMethodInput.addEventListener('input', function () {
            handlePaymentMethodChange(this.value);
        });
        paymentMethodInput.addEventListener('change', function () {
            handlePaymentMethodChange(this.value);
        });
        if (paymentMethodInput.value) {
            handlePaymentMethodChange(paymentMethodInput.value);
        }
    }

    // 10. Setup Real-time Amount in Words Converter for Daily & Monthly Limits
    setupTransactionLimitWords();

    // 11. Setup Real-time Settlement Account Duplicacy Checker
    setupSettlementAccountDuplicacyCheck();

    // 12. Setup Remarks Character Counter
    const remarksEl = document.getElementById('remarksInput');
    if (remarksEl) {
        updateRemarksCount(remarksEl);
    }

    // 13. Setup Acknowledgment Checkbox Binding
    setupAcknowledgmentCheckbox();
    initDocumentCheckboxes();
}

// ----------------------------------------------------
// Required Documents Modern Upload Handlers
// ----------------------------------------------------
function triggerDocFileInput(fileInputId) {
    const input = document.getElementById(fileInputId);
    if (input) input.click();
}

function handleDocDragOver(e) {
    e.preventDefault();
    e.stopPropagation();
    e.currentTarget.classList.add('dragover');
}

function handleDocDragLeave(e) {
    e.preventDefault();
    e.stopPropagation();
    e.currentTarget.classList.remove('dragover');
}

function handleDocDrop(e, fileInputId, promptId, previewId, cardId) {
    e.preventDefault();
    e.stopPropagation();
    e.currentTarget.classList.remove('dragover');
    if (e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files.length > 0) {
        const input = document.getElementById(fileInputId);
        if (input) {
            input.files = e.dataTransfer.files;
            handleDocFileChange(input, promptId, previewId, cardId);
        }
    }
}

function handleDocFileChange(input, promptId, previewId, cardId) {
    const prompt = document.getElementById(promptId);
    const preview = document.getElementById(previewId);
    const card = document.getElementById(cardId);

    if (!input || !input.files || input.files.length === 0) {
        if (prompt) prompt.style.display = 'block';
        if (preview) preview.style.display = 'none';
        if (card) card.classList.remove('has-file');
        return;
    }

    const file = input.files[0];
    const maxBytes = 10 * 1024 * 1024; // 10MB
    const ext = file.name.split('.').pop().toLowerCase();
    const allowed = ['pdf', 'jpg', 'jpeg', 'png'];

    if (!allowed.includes(ext)) {
        alert('Invalid file format. Please upload PDF, JPG, or PNG.');
        input.value = '';
        if (prompt) prompt.style.display = 'block';
        if (preview) preview.style.display = 'none';
        if (card) card.classList.remove('has-file');
        return;
    }

    if (file.size > maxBytes) {
        alert('File size exceeds 10MB limit. Please choose a smaller file.');
        input.value = '';
        if (prompt) prompt.style.display = 'block';
        if (preview) preview.style.display = 'none';
        if (card) card.classList.remove('has-file');
        return;
    }

    // Format size (use non-breaking space to prevent 125 and KB from breaking across lines)
    let formattedSize = '';
    if (file.size < 1024 * 1024) {
        formattedSize = Math.max(1, Math.round(file.size / 1024)) + '\u00A0KB';
    } else {
        formattedSize = (file.size / (1024 * 1024)).toFixed(1) + '\u00A0MB';
    }

    // Dynamic icon based on file type
    let iconHtml = '<i class="bi bi-file-earmark-check-fill text-success fs-4"></i>';
    if (ext === 'pdf') {
        iconHtml = '<i class="bi bi-file-earmark-pdf-fill text-danger fs-4"></i>';
    } else if (['jpg', 'jpeg', 'png'].includes(ext)) {
        iconHtml = '<i class="bi bi-file-earmark-image-fill text-primary fs-4"></i>';
    }

    if (preview) {
        const iconEl = preview.querySelector('.doc-file-icon');
        const nameEl = preview.querySelector('.doc-file-name');
        const sizeEl = preview.querySelector('.doc-file-size');
        if (iconEl) iconEl.innerHTML = iconHtml;
        if (nameEl) {
            nameEl.innerText = file.name;
            nameEl.title = file.name;
        }
        if (sizeEl) sizeEl.innerText = formattedSize;
        preview.style.display = 'block';
    }
    if (prompt) prompt.style.display = 'none';
    if (card) {
        card.classList.add('has-file');
        card.classList.add('active');
    }
}

function clearDocFile(fileInputId, promptId, previewId, cardId) {
    const input = document.getElementById(fileInputId);
    const prompt = document.getElementById(promptId);
    const preview = document.getElementById(previewId);
    const card = document.getElementById(cardId);

    if (input) input.value = '';
    if (prompt) prompt.style.display = 'block';
    if (preview) preview.style.display = 'none';
    if (card) card.classList.remove('has-file');
}

function handleDocCheckboxToggle(cbId, boxId, cardId, fileInputId, promptId, previewId) {
    const cb = document.getElementById(cbId);
    const box = document.getElementById(boxId);
    const card = document.getElementById(cardId);
    if (!promptId && fileInputId) promptId = fileInputId.replace('file_', 'prompt_');
    if (!previewId && fileInputId) previewId = fileInputId.replace('file_', 'preview_');

    if (!cb) return;
    if (cb.checked) {
        if (box) box.style.display = 'block';
        if (card) card.classList.add('active');
        const fileIn = document.getElementById(fileInputId);
        if (fileIn && fileIn.files && fileIn.files.length > 0) {
            handleDocFileChange(fileIn, promptId, previewId, cardId);
        }
    } else {
        if (box) box.style.display = 'none';
        if (card) {
            card.classList.remove('active');
            card.classList.remove('has-file');
        }
        if (fileInputId) {
            clearDocFile(fileInputId, promptId, previewId, cardId);
        }
    }
}

function initDocumentCheckboxes() {
    const docConfigs = [
        { key: 'docTradeLicense', file: 'file_tradeLicense', prompt: 'prompt_tradeLicense', prev: 'preview_tradeLicense' },
        { key: 'docNationalId', file: 'file_nid', prompt: 'prompt_nid', prev: 'preview_nid' },
        { key: 'docPhoto', file: 'file_photo', prompt: 'prompt_photo', prev: 'preview_photo' },
        { key: 'docBankProof', file: 'file_bankProof', prompt: 'prompt_bankProof', prev: 'preview_bankProof' },
        { key: 'docTinCert', file: 'file_tinCert', prompt: 'prompt_tinCert', prev: 'preview_tinCert' },
        { key: 'docBin', file: 'file_bin', prompt: 'prompt_bin', prev: 'preview_bin' },
        { key: 'docPartnershipDeed', file: 'file_partnershipDeed', prompt: 'prompt_partnershipDeed', prev: 'preview_partnershipDeed' },
        { key: 'docOther', file: 'file_otherDoc', prompt: 'prompt_otherDoc', prev: 'preview_otherDoc' }
    ];

    docConfigs.forEach(function (cfg) {
        const cbId = 'cb_' + cfg.key;
        const boxId = 'box_' + cfg.key;
        const cardId = 'card_' + cfg.key;
        const cb = document.getElementById(cbId);
        if (cb && cb.checked) {
            handleDocCheckboxToggle(cbId, boxId, cardId, cfg.file, cfg.prompt, cfg.prev);
        }
    });
}

// ----------------------------------------------------
// Remarks Input Sanitization & Character Limit (250)
// ----------------------------------------------------
function handleRemarksInput(el) {
    if (!el) return;
    // Allow English & Bangla letters, numbers, spaces, newlines, and standard sentence punctuation
    const sanitized = el.value.replace(/[^-a-zA-Z0-9\u0980-\u09FF\u0964\u0965\s.,_'\"/()?!:;&%+#@\r\n]/g, '');
    if (sanitized !== el.value) {
        el.value = sanitized;
    }
    if (el.value.length > 250) {
        el.value = el.value.substring(0, 250);
    }
    updateRemarksCount(el);
    validateField(el);
}

function updateRemarksCount(el) {
    const counter = document.getElementById('remarksCharCount');
    if (counter && el) {
        const len = el.value ? el.value.length : 0;
        counter.textContent = `${len} / 250`;
        if (len >= 250) {
            counter.className = 'text-danger fw-bold small';
        } else if (len >= 225) {
            counter.className = 'text-warning fw-semibold small';
        } else {
            counter.className = 'text-muted small';
        }
    }
}

// ----------------------------------------------------
// Amount in Words Functions (Daily & Monthly Limits)
// ----------------------------------------------------
/**
 * Converts a numeric amount to English words in Bangladeshi / South Asian financial denominations
 * e.g. 50000 -> "Fifty Thousand Taka Only"
 *      500000 -> "Five Lakh Taka Only"
 */
function convertAmountToWords(amount) {
    if (!amount) return '';
    const cleanStr = String(amount).replace(/[^0-9]/g, '');
    if (!cleanStr || cleanStr === '0') return '';

    const num = parseInt(cleanStr, 10);
    if (isNaN(num) || num <= 0) return '';

    const units = ['', 'One', 'Two', 'Three', 'Four', 'Five', 'Six', 'Seven', 'Eight', 'Nine', 'Ten',
        'Eleven', 'Twelve', 'Thirteen', 'Fourteen', 'Fifteen', 'Sixteen', 'Seventeen', 'Eighteen', 'Nineteen'];
    const tens = ['', '', 'Twenty', 'Thirty', 'Forty', 'Fifty', 'Sixty', 'Seventy', 'Eighty', 'Ninety'];

    function numToWords(n) {
        if (n === 0) return '';
        if (n < 20) return units[n];
        if (n < 100) return tens[Math.floor(n / 10)] + (n % 10 !== 0 ? ' ' + units[n % 10] : '');
        if (n < 1000) return units[Math.floor(n / 100)] + ' Hundred' + (n % 100 !== 0 ? ' ' + numToWords(n % 100) : '');
        if (n < 100000) return numToWords(Math.floor(n / 1000)) + ' Thousand' + (n % 1000 !== 0 ? ' ' + numToWords(n % 1000) : '');
        if (n < 10000000) return numToWords(Math.floor(n / 100000)) + ' Lakh' + (n % 100000 !== 0 ? ' ' + numToWords(n % 100000) : '');
        return numToWords(Math.floor(n / 10000000)) + ' Crore' + (n % 10000000 !== 0 ? ' ' + numToWords(n % 10000000) : '');
    }

    const words = numToWords(num).trim();
    return words ? words + ' Taka Only' : '';
}

function setupTransactionLimitWords() {
    const dailyInput = document.getElementById('dailyLimit');
    const monthlyInput = document.getElementById('monthlyLimit');
    const dailyWords = document.getElementById('dailyLimitWords');
    const monthlyWords = document.getElementById('monthlyLimitWords');

    function updateWords(input, display) {
        if (!input || !display) return;
        const val = input.value;
        const words = convertAmountToWords(val);
        if (words) {
            display.innerHTML = '<i class="bi bi-card-text me-1"></i> ' + words;
            display.style.display = 'block';
        } else {
            display.innerHTML = '';
            display.style.display = 'none';
        }
    }

    if (dailyInput && dailyWords) {
        dailyInput.addEventListener('input', function () {
            this.value = this.value.replace(/[^0-9]/g, '');
            updateWords(this, dailyWords);
            if (this.dataset.touched === 'true' || this.value || (monthlyInput && monthlyInput.value)) {
                validateTransactionLimits();
            }
        });
        dailyInput.addEventListener('change', function () {
            updateWords(this, dailyWords);
            validateTransactionLimits();
        });
        updateWords(dailyInput, dailyWords);
    }

    if (monthlyInput && monthlyWords) {
        monthlyInput.addEventListener('input', function () {
            this.value = this.value.replace(/[^0-9]/g, '');
            updateWords(this, monthlyWords);
            if (this.dataset.touched === 'true' || this.value || (dailyInput && dailyInput.value)) {
                validateTransactionLimits();
            }
        });
        monthlyInput.addEventListener('change', function () {
            updateWords(this, monthlyWords);
            validateTransactionLimits();
        });
        updateWords(monthlyInput, monthlyWords);
    }
}

function validateTransactionLimits() {
    const dailyInput = document.getElementById('dailyLimit') || document.querySelector('[name="dailyLimit"]');
    const monthlyInput = document.getElementById('monthlyLimit') || document.querySelector('[name="monthlyLimit"]');
    if (!dailyInput || !monthlyInput) return true;

    const dailyVal = dailyInput.value ? dailyInput.value.trim() : '';
    const monthlyVal = monthlyInput.value ? monthlyInput.value.trim() : '';

    if (!dailyVal && !monthlyVal) return true;

    const dailyPatternOk = /^[1-9]\d*$/.test(dailyVal);
    const monthlyPatternOk = /^[1-9]\d*$/.test(monthlyVal);

    if (dailyVal && !dailyPatternOk) {
        dailyInput.classList.remove('is-valid');
        dailyInput.classList.add('is-invalid');
        setFieldFeedback(dailyInput, 'Daily limit must be a whole number greater than 0');
    }
    if (monthlyVal && !monthlyPatternOk) {
        monthlyInput.classList.remove('is-valid');
        monthlyInput.classList.add('is-invalid');
        setFieldFeedback(monthlyInput, 'Monthly limit must be a whole number greater than 0');
    }

    if (dailyPatternOk && monthlyPatternOk) {
        const daily = parseFloat(dailyVal);
        const monthly = parseFloat(monthlyVal);

        if (daily > monthly) {
            dailyInput.classList.remove('is-valid');
            dailyInput.classList.add('is-invalid');
            setFieldFeedback(dailyInput, 'Daily limit cannot exceed monthly limit (Monthly: ৳ ' + monthly.toLocaleString('en-IN') + ')');

            monthlyInput.classList.remove('is-valid');
            monthlyInput.classList.add('is-invalid');
            setFieldFeedback(monthlyInput, 'Monthly limit must be ≥ daily limit (Daily: ৳ ' + daily.toLocaleString('en-IN') + ')');
            return false;
        } else {
            dailyInput.classList.remove('is-invalid');
            dailyInput.classList.add('is-valid');
            clearFieldFeedback(dailyInput);

            monthlyInput.classList.remove('is-invalid');
            monthlyInput.classList.add('is-valid');
            clearFieldFeedback(monthlyInput);
            return true;
        }
    }

    return !dailyVal || !monthlyVal || (dailyPatternOk && monthlyPatternOk);
}

// ----------------------------------------------------
// Terminal & MCC Functions
// ----------------------------------------------------
function filterMccOptions(index, query) {
    const list = document.getElementById('mccList_' + index);
    if (!list) return;

    const q = (query || '').trim().toLowerCase();
    const currentMcc = (terminals[index] && terminals[index].mcc) ? terminals[index].mcc : '';

    const matches = MCC_CODES.filter(m => {
        if (!m) return false;
        if (!q) return true;
        const code = (m.code || '').toLowerCase();
        const cat = (m.categoryName || '').toLowerCase();
        const combined = (code + ' - ' + cat).toLowerCase();
        return code.includes(q) || cat.includes(q) || combined.includes(q);
    });

    if (matches.length === 0) {
        list.innerHTML = '<div class="mcc-search-empty">No matching MCC found</div>';
    } else {
        list.innerHTML = matches.map(m => {
            const isSelected = m.code === currentMcc;
            const itemClass = isSelected ? 'mcc-search-item active' : 'mcc-search-item';
            const checkIcon = isSelected ? '<i class="bi bi-check2 text-success ms-auto"></i>' : '';
            return '<div class="' + itemClass + '" data-code="' + m.code + '" onmousedown="selectMcc(' + index + ', \'' + m.code + '\')">' +
                '<span>' + m.code + ' - ' + (m.categoryName || '') + '</span>' + checkIcon + '</div>';
        }).join('');
    }
    list.style.display = 'block';

    const selectedItem = list.querySelector('.mcc-search-item.active') || list.querySelector('.mcc-search-item');
    if (selectedItem) {
        selectedItem.scrollIntoView({ block: 'nearest' });
    }
}

function selectMcc(index, code) {
    const cleanCode = normalizeMccCode(code) || code;
    if (terminals[index]) {
        terminals[index].mcc = cleanCode;
        const businessMcc = getSelectedBusinessMcc();
        terminals[index]._mccManuallyEdited = Boolean(cleanCode && cleanCode !== businessMcc);
    }
    const input = document.getElementById('mccInput_' + index);
    const list = document.getElementById('mccList_' + index);
    if (input) {
        input.value = formatMccDisplay(cleanCode) || (cleanCode + ' - ' + (MCC_MAP[cleanCode] || ''));
        validateField(input);
    }
    if (list) list.style.display = 'none';
}

function handleMccKeydown(e, index) {
    const list = document.getElementById('mccList_' + index);
    if (!list) return;

    if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        if (list.style.display === 'none') {
            filterMccOptions(index, '');
            return;
        }
    }

    if (list.style.display === 'none') return;

    const items = list.querySelectorAll('.mcc-search-item');
    if (items.length === 0) return;

    let activeIndex = -1;
    for (let i = 0; i < items.length; i++) {
        if (items[i].classList.contains('kb-highlight')) {
            activeIndex = i;
            break;
        }
    }

    const highlightItem = (item, isHighlight) => {
        if (isHighlight) {
            item.classList.add('kb-highlight');
            item.scrollIntoView({ block: 'nearest' });
        } else {
            item.classList.remove('kb-highlight');
        }
    };

    if (e.key === 'ArrowDown') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex + 1) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'ArrowUp') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex - 1 + items.length) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'Enter') {
        e.preventDefault();
        if (activeIndex > -1) {
            const code = items[activeIndex].getAttribute('data-code');
            if (code) selectMcc(index, code);
        } else if (items.length > 0) {
            const selectedOpt = list.querySelector('.mcc-search-item.active') || items[0];
            const code = selectedOpt.getAttribute('data-code');
            if (code) selectMcc(index, code);
        }
    } else if (e.key === 'Escape') {
        list.style.display = 'none';
    }
}



// ----------------------------------------------------
// Business MCC Search Functions (Matches Terminal MCC Search)
// ----------------------------------------------------
function filterBusinessMcc(query) {
    const list = document.getElementById('businessMccList');
    if (!list) return;

    const q = (query || '').trim().toLowerCase();
    const hidden = document.getElementById('merchantCategoryCodeHidden');
    const currentMcc = hidden ? (hidden.value || '').trim() : '';

    const matches = MCC_CODES.filter(m => {
        if (!m) return false;
        if (!q) return true;
        const code = (m.code || '').toLowerCase();
        const cat = (m.categoryName || '').toLowerCase();
        const combined = (code + ' - ' + cat).toLowerCase();
        return code.includes(q) || cat.includes(q) || combined.includes(q);
    });

    if (matches.length === 0) {
        list.innerHTML = '<div class="mcc-search-empty">No matching MCC found</div>';
    } else {
        list.innerHTML = matches.map(m => {
            const isSelected = m.code === currentMcc;
            const itemClass = isSelected ? 'mcc-search-item active' : 'mcc-search-item';
            const checkIcon = isSelected ? '<i class="bi bi-check2 text-success ms-auto"></i>' : '';
            return '<div class="' + itemClass + '" data-code="' + m.code + '" onmousedown="selectBusinessMcc(\'' + m.code + '\')">' +
                '<span>' + m.code + ' - ' + (m.categoryName || '') + '</span>' + checkIcon + '</div>';
        }).join('');
    }
    list.style.display = 'block';

    const selectedItem = list.querySelector('.mcc-search-item.active') || list.querySelector('.mcc-search-item');
    if (selectedItem) {
        selectedItem.scrollIntoView({ block: 'nearest' });
    }
}

function selectBusinessMcc(code) {
    const cleanCode = normalizeMccCode(code) || code;
    const prevCode = lastSyncedBusinessMcc || getSelectedBusinessMcc();
    const hidden = document.getElementById('merchantCategoryCodeHidden');
    const input = document.getElementById('businessMccInput');
    const list = document.getElementById('businessMccList');
    if (hidden) hidden.value = cleanCode;
    if (input) {
        input.value = formatMccDisplay(cleanCode) || (cleanCode + ' - ' + (MCC_MAP[cleanCode] || ''));
        if (typeof validateField === 'function') {
            validateField(input);
        }
    }
    if (list) list.style.display = 'none';
    if (normalizeMccCode(cleanCode)) {
        syncBusinessMccToTerminals(cleanCode, prevCode);
        lastSyncedBusinessMcc = normalizeMccCode(cleanCode);
    }
}

function handleBusinessMccKeydown(e) {
    const list = document.getElementById('businessMccList');
    if (!list) return;

    if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        if (list.style.display === 'none') {
            filterBusinessMcc('');
            return;
        }
    }

    if (list.style.display === 'none') return;

    const items = list.querySelectorAll('.mcc-search-item');
    if (items.length === 0) return;

    let activeIndex = -1;
    for (let i = 0; i < items.length; i++) {
        if (items[i].classList.contains('kb-highlight')) {
            activeIndex = i;
            break;
        }
    }

    const highlightItem = (item, isHighlight) => {
        if (isHighlight) {
            item.classList.add('kb-highlight');
            item.scrollIntoView({ block: 'nearest' });
        } else {
            item.classList.remove('kb-highlight');
        }
    };

    if (e.key === 'ArrowDown') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex + 1) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'ArrowUp') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex - 1 + items.length) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'Enter') {
        e.preventDefault();
        if (activeIndex > -1) {
            const code = items[activeIndex].getAttribute('data-code');
            if (code) selectBusinessMcc(code);
        } else if (items.length > 0) {
            const selectedOpt = list.querySelector('.mcc-search-item.active') || items[0];
            const code = selectedOpt.getAttribute('data-code');
            if (code) selectBusinessMcc(code);
        }
    } else if (e.key === 'Escape') {
        list.style.display = 'none';
    }
}

// Close MCC dropdown when clicking outside
document.addEventListener('click', (e) => {
    document.querySelectorAll('.mcc-search-list').forEach(list => {
        if (!list.parentElement.contains(e.target)) {
            list.style.display = 'none';
        }
    });
});

function getDisplayValue(item, displayKey) {
    if (!item) return '';
    if (displayKey && item[displayKey] !== undefined && item[displayKey] !== null && String(item[displayKey]).trim() !== '') {
        return String(item[displayKey]);
    }
    if (item.branchName || item.branchCode) {
        return (item.branchName || '') + (item.branchCode ? ' (' + item.branchCode + ')' : '');
    }
    if (item.description) return String(item.description);
    if (item.merchantType) return String(item.merchantType);
    if (item.districtName) return String(item.districtName);
    if (item.paymentMode) return String(item.paymentMode);
    if (item.name) return String(item.name);
    return '';
}

// Generic Dropdown Logic
function filterGenericOptions(listId, displayInputId, items, query, displayKey, hiddenInputId = null, valueKey = null) {
    const list = document.getElementById(listId);
    if (!list) return;

    // Fallback to global list if items empty
    let sourceItems = (items && items.length > 0) ? items : [];
    if (sourceItems.length === 0) {
        if (listId === 'branchList') sourceItems = BRANCHES;
        else if (listId === 'businessTypeList') sourceItems = (BUSINESS_TYPES && BUSINESS_TYPES.length > 0) ? BUSINESS_TYPES : [{ description: 'Sole Proprietorship' }, { description: 'Partnership' }, { description: 'Limited Company' }, { description: 'Other' }];
        else if (listId === 'businessTypeList') sourceItems = BUSINESS_TYPES;
        else if (listId === 'merchantTypeList') sourceItems = MERCHANT_TYPES;
        else if (listId === 'districtList') sourceItems = DISTRICTS;
        else if (listId === 'paymentMethodList') sourceItems = PAYMENT_MODES;
        else if (listId === 'outletLocationList') sourceItems = OUTLET_LOCATIONS;
        else if (listId === 'spaceOwnershipList') sourceItems = SPACE_OWNERSHIPS;
        else if (listId === 'otherBankPosList') sourceItems = OTHER_BANK_POS_OPTIONS;
    }

    const q = (query || '').trim().toLowerCase();
    const displayInput = document.getElementById(displayInputId);
    const currentDisplay = displayInput ? displayInput.value.trim() : '';

    const matches = sourceItems.filter(item => {
        if (!item) return false;
        const displayVal = getDisplayValue(item, displayKey);
        if (q === '') return true;
        const bName = (item.branchName || item.name || '').toLowerCase();
        const bCode = (item.branchCode || item.code || '').toLowerCase();
        const disp = displayVal.toLowerCase();
        return bName.includes(q) || bCode.includes(q) || disp.includes(q);
    }).slice(0, 100);

    if (matches.length === 0) {
        list.innerHTML = '<div class="mcc-search-empty">No options found</div>';
    } else {
        list.innerHTML = matches.map(item => {
            const displayVal = getDisplayValue(item, displayKey);
            const hiddenVal = (valueKey && item[valueKey] !== undefined) ? item[valueKey] : (item.id !== undefined ? item.id : displayVal);
            const isSelected = currentDisplay && displayVal.toLowerCase() === currentDisplay.toLowerCase();
            const dispEsc = String(displayVal).replace(/'/g, "\\'");
            const hidEsc = String(hiddenVal).replace(/'/g, "\\'");
            const hIdEsc = hiddenInputId ? String(hiddenInputId).replace(/'/g, "\\'") : '';
            const itemClass = isSelected ? 'mcc-search-item active' : 'mcc-search-item';
            const checkIcon = isSelected ? '<i class="bi bi-check2 text-success ms-auto"></i>' : '';
            return '<div class="' + itemClass + '" data-code="' + hidEsc + '" data-display="' + dispEsc + '" onmousedown="selectGenericOption(\'' + displayInputId + '\', \'' + listId + '\', \'' + dispEsc + '\', \'' + hIdEsc + '\', \'' + hidEsc + '\')">' +
                '<span>' + displayVal + '</span>' + checkIcon + '</div>';
        }).join('');
    }
    list.style.display = 'block';

    const selectedItem = list.querySelector('.mcc-search-item.active') || list.querySelector('.mcc-search-item');
    if (selectedItem) {
        selectedItem.scrollIntoView({ block: 'nearest' });
    }
}

function selectGenericOption(displayInputId, listId, displayValue, hiddenInputId = '', hiddenValue = '') {
    const displayInput = document.getElementById(displayInputId);
    const hiddenInput = hiddenInputId ? document.getElementById(hiddenInputId) : null;
    const list = document.getElementById(listId);

    if (displayInput) {
        displayInput.value = displayValue;
        displayInput.setCustomValidity('');
        validateField(displayInput);
        if (displayInputId === 'paymentMethodInput') {
            handlePaymentMethodChange(displayValue);
        }
        if (displayInputId === 'branchInput' || hiddenInputId === 'branchIdHidden') {
            const addon = document.getElementById('branchCodeAddon');
            const suffix = document.getElementById('settlementAccountSuffix');
            const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');
            const match = displayValue.match(/\(([^)]+)\)/);
            if (addon && match && match[1]) {
                const newBranchCode = match[1];
                addon.innerText = newBranchCode;
                const isRemote = remoteCheckbox && remoteCheckbox.checked;
                if (!isRemote && suffix && suffix.value) {
                    let clean = suffix.value.replace(/\D/g, '');
                    if (clean.length === 19) {
                        clean = clean.substring(8);
                    } else if (clean.length === 15) {
                        clean = clean.substring(4);
                    } else if (clean.length > 11 && clean.startsWith(newBranchCode)) {
                        clean = clean.substring(newBranchCode.length);
                    }
                    suffix.value = clean.substring(0, 11);
                    validateField(suffix);
                }
            }
        }
    }
    if (hiddenInput) {
        hiddenInput.value = hiddenValue;
        hiddenInput.setCustomValidity('');
        validateField(hiddenInput); // Trigger validation if it has any
    }
    if (list) list.style.display = 'none';
}

function handleGenericKeydown(e, listId, displayInputId, hiddenInputId = '') {
    const list = document.getElementById(listId);
    if (!list) return;

    if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        if (list.style.display === 'none') {
            filterGenericOptions(listId, displayInputId, [], '', '');
            return;
        }
    }

    if (list.style.display === 'none') return;

    const items = list.querySelectorAll('.mcc-search-item');
    if (items.length === 0) return;

    let activeIndex = -1;
    for (let i = 0; i < items.length; i++) {
        if (items[i].classList.contains('kb-highlight')) {
            activeIndex = i;
            break;
        }
    }

    const highlightItem = (item, isHighlight) => {
        if (isHighlight) {
            item.classList.add('kb-highlight');
            item.scrollIntoView({ block: 'nearest' });
        } else {
            item.classList.remove('kb-highlight');
        }
    };

    if (e.key === 'ArrowDown') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex + 1) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'ArrowUp') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex - 1 + items.length) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'Enter') {
        e.preventDefault();
        if (activeIndex > -1) {
            const hidVal = items[activeIndex].getAttribute('data-code');
            const dispVal = items[activeIndex].getAttribute('data-display');
            if (dispVal) selectGenericOption(displayInputId, listId, dispVal, hiddenInputId, hidVal);
        } else if (items.length > 0) {
            const selectedOpt = list.querySelector('.mcc-search-item.active') || items[0];
            const hidVal = selectedOpt.getAttribute('data-code');
            const dispVal = selectedOpt.getAttribute('data-display');
            if (dispVal) selectGenericOption(displayInputId, listId, dispVal, hiddenInputId, hidVal);
        }
    } else if (e.key === 'Escape') {
        list.style.display = 'none';
    }
}

function renderTerminals() {
    const container = document.getElementById('terminalsListContainer');
    if (!container) return;

    container.innerHTML = '';
    const badge = document.getElementById('termCountBadge');
    if (badge) {
        badge.innerText = terminals.length + (terminals.length > 1 ? ' Terminals' : ' Terminal');
    }

    terminals.forEach((term, index) => {
        const card = document.createElement('div');
        card.className = 'terminal-item-card';
        card.innerHTML = `
            <div class="row g-2">
                <div class="col-12">
                    <div class="d-flex justify-content-between align-items-center mb-1">
                        <label class="f-label mb-0">Terminal #${index + 1} &mdash; MCC<span class="req">*</span></label>
                        ${terminals.length > 1 ? `
                            <button type="button" class="btn btn-sm btn-outline-danger py-0 px-2" style="font-size:0.75rem;" onclick="removeTerminal(${index})">
                                <i class="bi bi-trash me-1"></i> Remove
                            </button>
                        ` : ''}
                    </div>
                    <div class="mcc-search-wrap">
                        <input type="text" class="f-input" id="mccInput_${index}"
                            placeholder="Search by code or category (e.g. 5411 or grocery)"
                            autocomplete="off"
                            oninput="filterMccOptions(${index}, this.value)"
                            onfocus="this.select(); filterMccOptions(${index}, '')"
                            onclick="this.select(); filterMccOptions(${index}, '')"
                            onkeydown="handleMccKeydown(event, ${index})"
                            required>
                        <div class="mcc-search-list" id="mccList_${index}"></div>
                    </div>
                </div>
            </div>
        `;
        const mccInput = card.querySelector('#mccInput_' + index);
        if (mccInput) {
            const displayVal = formatMccDisplay(term.mcc);
            if (displayVal) {
                mccInput.value = displayVal;
            } else if (term.mcc) {
                mccInput.value = String(term.mcc);
            }
        }
        container.appendChild(card);
    });

    validateAllTerminalMobiles();
}

function handleTerminalMobileChange(index, input) {
    if (!input) return;
    const sanitized = TerminalMobileValidator.sanitize(input);
    if (terminals[index]) {
        terminals[index].terminalMobileNo = sanitized;
    }
    validateAllTerminalMobiles();
}

function handleTerminalMobilePaste(index, input, e) {
    setTimeout(() => {
        handleTerminalMobileChange(index, input);
    }, 10);
}

function getCurrentSettlementAccount() {
    const addon = document.getElementById('branchCodeAddon');
    const suffix = document.getElementById('settlementAccountSuffix');
    const hiddenSettlement = document.getElementById('settlementAccountInput');
    const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');

    if (suffix && suffix.value) {
        let val = (suffix.value || '').trim().replace(/\D/g, '');
        const isRemote = remoteCheckbox && remoteCheckbox.checked;
        if (isRemote) {
            return val;
        } else {
            const prefix = (addon && addon.style.display !== 'none') ? addon.innerText.replace(/[^0-9]/g, '').trim() : '';
            if (prefix && prefix !== '----') {
                if (val.length === 19 && val.startsWith(prefix + prefix)) val = val.substring(prefix.length * 2);
                else if (val.startsWith(prefix) && val.length > prefix.length) val = val.substring(prefix.length);
                return prefix + val;
            }
            return val;
        }
    }
    if (hiddenSettlement && hiddenSettlement.value) {
        return hiddenSettlement.value.trim();
    }
    return '';
}

function checkTerminalMobileDb(index, mobile, terminalId) {
    const settlementAccount = getCurrentSettlementAccount();
    const appHidden = document.querySelector('input[name="id"], input#applicationId');
    const applicationId = appHidden ? appHidden.value : null;

    TerminalMobileValidator.checkDatabase(mobile, {
        timerKey: `term_${index}`,
        terminalId: terminalId,
        applicationId: applicationId,
        settlementAccount: settlementAccount
    }, (exists) => {
        const inp = document.getElementById(`terminalMobile_${index}`);
        const errDiv = document.getElementById(`terminalMobileErr_${index}`);
        if (!inp || !errDiv) return;

        if (exists) {
            inp.classList.add('is-invalid');
            inp.classList.remove('is-valid');
            inp.setCustomValidity('This mobile number is already in use under this settlement account.');
            errDiv.innerHTML = '<i class="bi bi-exclamation-triangle-fill me-1"></i> Already in use under this settlement account!';
            errDiv.style.display = 'block';
        } else {
            if (!inp.validationMessage || inp.validationMessage.includes('settlement account') || inp.validationMessage.includes('another merchant')) {
                inp.classList.remove('is-invalid');
                inp.classList.add('is-valid');
                inp.setCustomValidity('');
                errDiv.innerText = '';
                errDiv.style.display = 'none';
            }
        }
    });
}

function validateAllTerminalMobiles() {
    const mobileInputs = document.querySelectorAll('.terminal-mobile-input');
    if (!mobileInputs || mobileInputs.length === 0) return true;

    const seenCounts = {};

    // 1. Count occurrences of each non-empty mobile number on this form
    mobileInputs.forEach((inp) => {
        const val = (inp.value || '').trim();
        if (val.length > 0) {
            seenCounts[val] = (seenCounts[val] || 0) + 1;
        }
    });

    let isValid = true;

    // 2. Validate each input against formatting and duplicate rules
    mobileInputs.forEach((inp, idx) => {
        const val = (inp.value || '').trim();
        const errDiv = document.getElementById(`terminalMobileErr_${idx}`);

        if (!val) {
            inp.classList.remove('is-invalid', 'is-valid');
            inp.setCustomValidity('');
            if (errDiv) { errDiv.style.display = 'none'; errDiv.innerText = ''; }
            return;
        }

        if (seenCounts[val] > 1) {
            // Duplicate detected among terminals on this form
            inp.classList.add('is-invalid');
            inp.classList.remove('is-valid');
            inp.setCustomValidity('Duplicate mobile number! Another terminal is already using this number.');
            if (errDiv) {
                errDiv.innerHTML = '<i class="bi bi-exclamation-circle-fill me-1"></i> Duplicate! Another terminal on this form has this same mobile number.';
                errDiv.style.display = 'block';
            }
            isValid = false;
            return;
        }

        const formatCheck = TerminalMobileValidator.validateFormat(val);
        if (!formatCheck.valid) {
            inp.classList.add('is-invalid');
            inp.classList.remove('is-valid');
            inp.setCustomValidity(formatCheck.message);
            if (errDiv) {
                errDiv.innerHTML = `<i class="${formatCheck.iconClass} me-1"></i> ${formatCheck.message}`;
                errDiv.style.display = 'block';
            }
            isValid = false;
            return;
        }

        // Valid locally -> Check DB-level uniqueness via shared validator
        inp.classList.remove('is-invalid');
        inp.classList.add('is-valid');
        inp.setCustomValidity('');
        if (errDiv && !errDiv.innerText.includes('another merchant') && !errDiv.innerText.includes('settlement account')) {
            errDiv.innerText = '';
            errDiv.style.display = 'none';
        }
        const termId = terminals[idx] ? terminals[idx].id : null;
        checkTerminalMobileDb(idx, val, termId);
    });

    return isValid;
}

function filterBulkMccOptions(query) {
    const list = document.getElementById('bulkTerminalMccList');
    if (!list) return;

    const q = (query || '').trim().toLowerCase();
    const bulkInput = document.getElementById('bulkTerminalMccInput');
    const currentMcc = normalizeMccCode(bulkInput ? bulkInput.value : '');

    const matches = MCC_CODES.filter(m => {
        if (!m) return false;
        if (!q) return true;
        const code = (m.code || '').toLowerCase();
        const cat = (m.categoryName || '').toLowerCase();
        const combined = (code + ' - ' + cat).toLowerCase();
        return code.includes(q) || cat.includes(q) || combined.includes(q);
    });

    if (matches.length === 0) {
        list.innerHTML = '<div class="mcc-search-empty">No matching MCC found</div>';
    } else {
        list.innerHTML = matches.map(m => {
            const isSelected = m.code === currentMcc;
            const itemClass = isSelected ? 'mcc-search-item active' : 'mcc-search-item';
            const checkIcon = isSelected ? '<i class="bi bi-check2 text-success ms-auto"></i>' : '';
            return '<div class="' + itemClass + '" data-code="' + m.code + '" onmousedown="selectBulkMcc(\'' + m.code + '\')">' +
                '<span>' + m.code + ' - ' + (m.categoryName || '') + '</span>' + checkIcon + '</div>';
        }).join('');
    }
    list.style.display = 'block';
}

function selectBulkMcc(code) {
    const cleanCode = normalizeMccCode(code) || code;
    const input = document.getElementById('bulkTerminalMccInput');
    const list = document.getElementById('bulkTerminalMccList');
    const errDiv = document.getElementById('bulkTerminalError');
    if (input) {
        input.value = formatMccDisplay(cleanCode) || (cleanCode + ' - ' + (MCC_MAP[cleanCode] || ''));
        input.classList.remove('is-invalid');
    }
    bulkMccManuallyEdited = Boolean(cleanCode && cleanCode !== getSelectedBusinessMcc());
    if (errDiv) errDiv.style.display = 'none';
    if (list) list.style.display = 'none';
}

function handleBulkMccKeydown(e) {
    const list = document.getElementById('bulkTerminalMccList');
    if (!list) return;

    if ((e.key === 'ArrowDown' || e.key === 'ArrowUp') && list.style.display === 'none') {
        filterBulkMccOptions('');
        return;
    }
    if (list.style.display === 'none') return;

    const items = list.querySelectorAll('.mcc-search-item');
    if (items.length === 0) return;

    let activeIndex = -1;
    for (let i = 0; i < items.length; i++) {
        if (items[i].classList.contains('kb-highlight')) {
            activeIndex = i;
            break;
        }
    }

    const highlightItem = (item, isHighlight) => {
        if (isHighlight) {
            item.classList.add('kb-highlight');
            item.scrollIntoView({ block: 'nearest' });
        } else {
            item.classList.remove('kb-highlight');
        }
    };

    if (e.key === 'ArrowDown') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex + 1) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'ArrowUp') {
        e.preventDefault();
        if (activeIndex > -1) highlightItem(items[activeIndex], false);
        activeIndex = (activeIndex - 1 + items.length) % items.length;
        highlightItem(items[activeIndex], true);
    } else if (e.key === 'Enter') {
        e.preventDefault();
        if (activeIndex > -1) {
            const code = items[activeIndex].getAttribute('data-code');
            if (code) selectBulkMcc(code);
        } else if (items.length > 0) {
            const selectedOpt = list.querySelector('.mcc-search-item.active') || items[0];
            const code = selectedOpt.getAttribute('data-code');
            if (code) selectBulkMcc(code);
        }
    } else if (e.key === 'Escape') {
        list.style.display = 'none';
    }
}

function createTerminalsByMcc() {
    const bulkInput = document.getElementById('bulkTerminalMccInput');
    const qtyInput = document.getElementById('bulkTerminalQtyInput');
    const errDiv = document.getElementById('bulkTerminalError');

    const rawMcc = bulkInput ? bulkInput.value : '';
    const resolvedMcc = normalizeMccCode(rawMcc) || getSelectedBusinessMcc();
    const qty = qtyInput ? parseInt(qtyInput.value, 10) : 1;

    if (errDiv) {
        errDiv.innerText = '';
        errDiv.style.display = 'none';
    }
    if (bulkInput) bulkInput.classList.remove('is-invalid');
    if (qtyInput) qtyInput.classList.remove('is-invalid');

    if (!resolvedMcc) {
        if (errDiv) {
            errDiv.innerText = 'Please select a valid MCC before creating terminals.';
            errDiv.style.display = 'block';
        }
        if (bulkInput) {
            bulkInput.classList.add('is-invalid');
            bulkInput.focus();
        }
        return;
    }

    if (isNaN(qty) || qty < 1 || qty > 100) {
        if (errDiv) {
            errDiv.innerText = 'Please enter a valid number of terminals (1 to 100).';
            errDiv.style.display = 'block';
        }
        if (qtyInput) {
            qtyInput.classList.add('is-invalid');
            qtyInput.focus();
        }
        return;
    }

    // Ensure bulk MCC input displays the formatted MCC
    if (bulkInput) {
        bulkInput.value = formatMccDisplay(resolvedMcc) || resolvedMcc;
    }

    const businessMcc = getSelectedBusinessMcc();
    const isManuallyEdited = Boolean(businessMcc && resolvedMcc !== businessMcc);

    // If there is only 1 untouched placeholder terminal, replace it so entering N creates N terminals total
    const isSingleUntouchedPlaceholder = terminals.length === 1
        && !terminals[0].id
        && !terminals[0].terminalName
        && !terminals[0].terminalMobileNo
        && !terminals[0].location
        && !terminals[0]._mccManuallyEdited;

    if (isSingleUntouchedPlaceholder) {
        terminals = [];
    }

    for (let i = 0; i < qty; i++) {
        terminals.push({
            id: null,
            terminalName: '',
            mcc: resolvedMcc,
            terminalMobileNo: '',
            location: '',
            _mccManuallyEdited: isManuallyEdited
        });
    }

    renderTerminals();
}

function addNewTerminal() {
    const defaultMcc = getSelectedBusinessMcc();
    terminals.push({
        id: null,
        terminalName: '',
        mcc: defaultMcc,
        terminalMobileNo: '',
        location: '',
        _mccManuallyEdited: false
    });

    renderTerminals();
}

function removeTerminal(index) {
    if (terminals.length <= 1) return;
    terminals.splice(index, 1);
    renderTerminals();
}

// ----------------------------------------------------
// PDF File Upload & Validation Functions
// ----------------------------------------------------
function handleFileSelection(input) {
    const errorDiv = document.getElementById('fileErrorMsg');
    const progressContainer = document.getElementById('uploadProgressContainer');
    const attachedCard = document.getElementById('attachedFileCard');
    const inputWrapper = document.getElementById('fileInputWrapper');
    const fileNameSpan = document.getElementById('attachedFileName');
    const fileSizeSpan = document.getElementById('attachedFileSize');

    if (errorDiv) errorDiv.style.display = 'none';

    if (!input.files || input.files.length === 0) {
        removeUploadedFile();
        return;
    }

    const file = input.files[0];
    const maxSizeBytes = input.dataset.maxBytes ? parseInt(input.dataset.maxBytes, 10) : (1024 * 1024);
    const maxFormatted = input.dataset.maxFormatted || '1 MB';

    // Validate extension (.pdf only)
    const fileName = file.name.toLowerCase();
    if (!fileName.endsWith('.pdf')) {
        showFileError('Only PDF format (.pdf) is allowed.');
        input.value = '';
        return;
    }

    // Validate file size (dynamic limit)
    if (file.size > maxSizeBytes) {
        const currentSizeKb = (file.size / 1024).toFixed(1);
        showFileError('Warning: File size exceeds the ' + maxFormatted + ' limit (selected: ' + currentSizeKb + ' KB). Please select a file under ' + maxFormatted + '.');
        input.value = '';
        return;
    }

    // Hide input wrapper, show progress bar
    if (inputWrapper) inputWrapper.style.display = 'none';
    if (attachedCard) attachedCard.style.display = 'none';
    if (progressContainer) progressContainer.style.display = 'block';

    updateProgress(10);

    // Read file with progress simulation and FileReader
    const reader = new FileReader();

    reader.onprogress = function (e) {
        if (e.lengthComputable) {
            const percent = Math.min(90, Math.round((e.loaded / e.total) * 100));
            updateProgress(percent);
        }
    };

    reader.onload = function () {
        // Validate PDF Magic Bytes (%PDF anywhere in first 1024 bytes per ISO 32000-1)
        const bytes = new Uint8Array(reader.result);
        const searchLimit = Math.min(bytes.length, 1024);
        let isPdfMagic = false;
        for (let i = 0; i <= searchLimit - 4; i++) {
            if (bytes[i] === 0x25 &&       // '%'
                bytes[i + 1] === 0x50 &&   // 'P'
                bytes[i + 2] === 0x44 &&   // 'D'
                bytes[i + 3] === 0x46) {   // 'F'
                isPdfMagic = true;
                break;
            }
        }

        if (!isPdfMagic) {
            removeUploadedFile(true);
            showFileError('Invalid file content: The selected file is not a genuine PDF document.');
            return;
        }

        updateProgress(100);
        setTimeout(() => {
            if (progressContainer) progressContainer.style.display = 'none';
            if (fileNameSpan) fileNameSpan.textContent = file.name;
            if (fileSizeSpan) fileSizeSpan.textContent = (file.size / 1024).toFixed(1) + ' KB';
            if (attachedCard) attachedCard.style.display = 'block';
        }, 250);
    };

    reader.onerror = function () {
        removeUploadedFile(true);
        showFileError('Failed to read file. Please try again.');
    };

    reader.readAsArrayBuffer(file);
}

function updateProgress(percent) {
    const progressBar = document.getElementById('uploadProgressBar');
    const progressPercentText = document.getElementById('progressPercentText');
    if (progressBar) {
        progressBar.style.width = percent + '%';
        progressBar.setAttribute('aria-valuenow', percent);
    }
    if (progressPercentText) {
        progressPercentText.textContent = percent + '%';
    }
}

function showFileError(msg) {
    const errorDiv = document.getElementById('fileErrorMsg');
    if (errorDiv) {
        errorDiv.innerHTML = '<i class="bi bi-exclamation-triangle-fill me-1"></i> ' + msg;
        errorDiv.style.display = 'block';
    } else {
        alert(msg);
    }
}

function showFileUploader() {
    const existingCard = document.getElementById('existingFileCard');
    const inputWrapper = document.getElementById('fileInputWrapper');
    const attachedCard = document.getElementById('attachedFileCard');
    const errorDiv = document.getElementById('fileErrorMsg');

    if (existingCard) existingCard.style.display = 'none';
    if (attachedCard) attachedCard.style.display = 'none';
    if (inputWrapper) inputWrapper.style.display = 'block';
    if (errorDiv) errorDiv.style.display = 'none';
}

function cancelFileReplacement() {
    const existingCard = document.getElementById('existingFileCard');
    const inputWrapper = document.getElementById('fileInputWrapper');
    const attachedCard = document.getElementById('attachedFileCard');
    const input = document.getElementById('applicationFormFile');
    const errorDiv = document.getElementById('fileErrorMsg');

    if (input) input.value = '';
    if (attachedCard) attachedCard.style.display = 'none';
    if (errorDiv) errorDiv.style.display = 'none';

    if (existingCard) {
        existingCard.style.display = 'block';
        if (inputWrapper) inputWrapper.style.display = 'none';
    } else {
        if (inputWrapper) inputWrapper.style.display = 'block';
    }
}

function removeUploadedFile(keepError = false, revertToExisting = false) {
    const input = document.getElementById('applicationFormFile');
    const inputWrapper = document.getElementById('fileInputWrapper');
    const progressContainer = document.getElementById('uploadProgressContainer');
    const attachedCard = document.getElementById('attachedFileCard');
    const existingCard = document.getElementById('existingFileCard');
    const errorDiv = document.getElementById('fileErrorMsg');

    if (input) input.value = '';
    if (progressContainer) progressContainer.style.display = 'none';
    if (attachedCard) attachedCard.style.display = 'none';

    if (revertToExisting && existingCard) {
        existingCard.style.display = 'block';
        if (inputWrapper) inputWrapper.style.display = 'none';
    } else {
        if (inputWrapper) inputWrapper.style.display = 'block';
    }

    if (!keepError && errorDiv) {
        errorDiv.style.display = 'none';
    }
    updateProgress(0);
}

function clearRetainedFile() {
    const retainedCard = document.getElementById('retainedFileCard');
    const inputWrapper = document.getElementById('fileInputWrapper');
    const fileInput = document.getElementById('applicationFormFile');

    if (retainedCard) retainedCard.style.display = 'none';
    if (inputWrapper) inputWrapper.style.display = 'block';
    if (fileInput) {
        fileInput.value = '';
        fileInput.setAttribute('required', 'required');
    }

    let clearInput = document.getElementById('clearRetainedFileInput');
    if (!clearInput) {
        clearInput = document.createElement('input');
        clearInput.type = 'hidden';
        clearInput.id = 'clearRetainedFileInput';
        clearInput.name = 'clearRetainedFile';
        clearInput.value = 'true';
        const form = document.getElementById('bqrEntryForm') || document.querySelector('form');
        if (form) form.appendChild(clearInput);
    } else {
        clearInput.value = 'true';
    }
}

// ----------------------------------------------------
// Settlement Account Branch Code & Suffix Handlers
// ----------------------------------------------------
const VALID_SETTLEMENT_PRECODES = ['121', '122', '141'];

function sanitizeSettlementPrecodeValue(rawDigits) {
    if (!rawDigits) {
        return { value: '', rejectedPrecode: false };
    }

    let accepted = '';
    if (rawDigits.length >= 1) {
        if (rawDigits[0] === '1') {
            accepted += '1';
        } else {
            return { value: '', rejectedPrecode: true };
        }
    }
    if (rawDigits.length >= 2) {
        if (rawDigits[1] === '2' || rawDigits[1] === '4') {
            accepted += rawDigits[1];
        } else {
            return { value: accepted, rejectedPrecode: true };
        }
    }
    if (rawDigits.length >= 3) {
        const third = rawDigits[2];
        const validThird = (accepted === '12' && (third === '1' || third === '2'))
            || (accepted === '14' && third === '1');
        if (validThird) {
            accepted += third;
        } else {
            return { value: accepted, rejectedPrecode: true };
        }
    }
    if (rawDigits.length > 3) {
        accepted += rawDigits.substring(3);
    }

    return { value: accepted, rejectedPrecode: false };
}

function sanitizeSettlementAccountSuffix(inputElement) {
    if (!inputElement) return;

    const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');
    const addon = document.getElementById('branchCodeAddon');
    const isRemote = remoteCheckbox && remoteCheckbox.checked;

    let val = (inputElement.value || '').replace(/\D/g, '');
    if (!isRemote) {
        const prefix = addon ? addon.innerText.replace(/[^0-9]/g, '').trim() : '';
        if (prefix && prefix !== '----') {
            if (val.length === 19 && val.startsWith(prefix + prefix)) {
                val = val.substring(prefix.length * 2);
            } else if (val.startsWith(prefix) && val.length > prefix.length) {
                val = val.substring(prefix.length);
            }
        }
    }

    const precodeResult = sanitizeSettlementPrecodeValue(val);
    const maxLen = isRemote ? 17 : 11;
    const cleaned = precodeResult.value.substring(0, maxLen);

    inputElement.value = cleaned;

    if (precodeResult.rejectedPrecode) {
        inputElement.dataset.precodeRejected = 'true';
        inputElement.dataset.touched = 'true';
        inputElement.classList.add('is-invalid');
        inputElement.classList.remove('is-valid');
        inputElement.setCustomValidity('Settlement Account must start with product code 121, 122, or 141');
        setFieldFeedback(inputElement, 'Settlement Account must start with product code 121, 122, or 141');
        const dupFeedback = document.getElementById('settlementAccountFeedback');
        if (dupFeedback) {
            dupFeedback.style.display = 'none';
            dupFeedback.innerHTML = '';
        }
    } else {
        delete inputElement.dataset.precodeRejected;
    }
}

function setupBranchCodeAddon(fallbackUserBranchCode) {
    const addon = document.getElementById('branchCodeAddon');
    const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');
    const suffixInput = document.getElementById('settlementAccountSuffix');
    const hiddenSettlement = document.getElementById('settlementAccountInput');

    function getActiveBranchCode() {
        // 1. Try any select element on the page (active or disabled)
        const branchSelects = document.querySelectorAll('select[name="branchId"], select#branchId, select.f-select');
        for (const select of branchSelects) {
            if (select && select.options && select.options.length > 0) {
                const opt = select.options[select.selectedIndex] || select.querySelector('option[selected]');
                if (opt && opt.text) {
                    const match = opt.text.match(/\(([^)]+)\)/);
                    if (match && match[1] && match[1] !== '----') {
                        return match[1];
                    }
                }
            }
        }

        // 2. Check if branch hidden input exists and match against BRANCHES list
        const branchHidden = document.querySelector('input[type="hidden"][name="branchId"]');
        if (branchHidden && branchHidden.value && Array.isArray(BRANCHES) && BRANCHES.length > 0) {
            const b = BRANCHES.find(item => String(item.id) === String(branchHidden.value));
            if (b && b.branchCode) {
                return b.branchCode;
            }
        }

        // 3. If hidden settlement account is 15 digits, the first 4 digits are the branch code
        if (hiddenSettlement && hiddenSettlement.value && hiddenSettlement.value.trim().length === 15) {
            return hiddenSettlement.value.trim().substring(0, 4);
        }

        // 4. Fallback to user branch code
        if (fallbackUserBranchCode && fallbackUserBranchCode !== '----') {
            return fallbackUserBranchCode;
        }

        return '----';
    }

    function updateAddon() {
        const code = getActiveBranchCode();
        if (addon) addon.innerText = code;
    }

    function toggleRemoteBranch(isRemote) {
        if (!suffixInput) return;

        if (isRemote) {
            // Remote branch enabled: Hide fixed branch code addon, single text box for 8 to 17 digits starting with 121/122/141
            if (addon) addon.style.display = 'none';
            suffixInput.placeholder = '8 to 17-digit account (121/122/141...)';
            suffixInput.setAttribute('maxlength', '17');
            suffixInput.setAttribute('minlength', '8');
            suffixInput.setAttribute('pattern', '^(121|122|141)\\d{5,14}$');
            suffixInput.setAttribute('title', 'Settlement Account must be 8 to 17 digits starting with product code 121, 122, or 141');
        } else {
            // Local branch with fixed branch code: Require exactly 11 digits starting with 121/122/141
            if (addon) addon.style.display = '';
            suffixInput.placeholder = '11-digit account (121/122/141...)';
            suffixInput.setAttribute('maxlength', '11');
            suffixInput.setAttribute('minlength', '11');
            suffixInput.setAttribute('pattern', '^(121|122|141)\\d{8}$');
            suffixInput.setAttribute('title', 'Settlement Account must be 11 digits starting with product code 121, 122, or 141');
        }

        // Live clean and re-validate if input has content
        if (suffixInput.value) {
            sanitizeSettlementAccountSuffix(suffixInput);
            if (suffixInput.dataset.touched === 'true' || suffixInput.classList.contains('is-invalid') || suffixInput.classList.contains('is-valid')) {
                validateField(suffixInput);
            }
        }
    }

    if (remoteCheckbox) {
        remoteCheckbox.addEventListener('change', function () {
            toggleRemoteBranch(this.checked);
        });
    }

    if (suffixInput) {
        suffixInput.addEventListener('paste', function () {
            setTimeout(function () {
                sanitizeSettlementAccountSuffix(suffixInput);
                if (suffixInput.dataset.touched === 'true' || suffixInput.classList.contains('is-invalid') || suffixInput.classList.contains('is-valid')) {
                    validateField(suffixInput);
                }
            }, 10);
        });
        suffixInput.addEventListener('change', function () {
            validateAllTerminalMobiles();
        });
        suffixInput.addEventListener('blur', function () {
            validateAllTerminalMobiles();
        });
    }

    // Attach change listener to all branch selects
    document.querySelectorAll('select[name="branchId"], select#branchId').forEach(select => {
        if (!select.disabled) {
            select.addEventListener('change', updateAddon);
        }
    });

    window.triggerRemoteBranchToggle = toggleRemoteBranch;
    updateAddon(); // Run initially
}

function handlePaymentMethodChange(methodName) {
    const isIbft = methodName && String(methodName).trim().toUpperCase() === 'IBFT';
    const ibftContainer = document.getElementById('ibftFieldsContainer');
    const bankNameInput = document.getElementById('bankNameInput');
    const bankBranchInput = document.getElementById('bankBranchInput');
    const routingNoInput = document.getElementById('routingNoInput');
    const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');

    if (isIbft) {
        // When IBFT is selected: Auto check Remote Branch and switch to Remote Branch mode
        if (remoteCheckbox) {
            remoteCheckbox.checked = true;
        }
        if (typeof window.triggerRemoteBranchToggle === 'function') {
            window.triggerRemoteBranchToggle(true);
        }

        // Show IBFT dynamic fields and make them required
        if (ibftContainer) {
            ibftContainer.style.display = 'block';
        }
        if (bankNameInput) {
            bankNameInput.setAttribute('required', 'required');
        }
        if (bankBranchInput) {
            bankBranchInput.setAttribute('required', 'required');
        }
        if (routingNoInput) {
            routingNoInput.setAttribute('required', 'required');
        }
    } else {
        // Own Account: Hide IBFT fields and remove required
        if (ibftContainer) {
            ibftContainer.style.display = 'none';
        }
        if (bankNameInput) {
            bankNameInput.removeAttribute('required');
            clearFieldFeedback(bankNameInput);
            bankNameInput.classList.remove('is-invalid', 'is-valid');
        }
        if (bankBranchInput) {
            bankBranchInput.removeAttribute('required');
            clearFieldFeedback(bankBranchInput);
            bankBranchInput.classList.remove('is-invalid', 'is-valid');
        }
        if (routingNoInput) {
            routingNoInput.removeAttribute('required');
            clearFieldFeedback(routingNoInput);
            routingNoInput.classList.remove('is-invalid', 'is-valid');
        }
    }
}

function prefillSettlementAccountSuffix() {
    const hiddenSettlement = document.getElementById('settlementAccountInput');
    const suffix = document.getElementById('settlementAccountSuffix');
    const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');
    const addon = document.getElementById('branchCodeAddon');
    const paymentMethodInput = document.getElementById('paymentMethodInput');
    const isIbft = paymentMethodInput && String(paymentMethodInput.value).trim().toUpperCase() === 'IBFT';

    if (hiddenSettlement && suffix && hiddenSettlement.value) {
        let fullAccount = hiddenSettlement.value.trim().replace(/\D/g, '');
        if (!fullAccount) return;

        // Clean any duplicate branch code if corrupted from previous submission (e.g. 19 digits)
        if (fullAccount.length === 19) {
            const first4 = fullAccount.substring(0, 4);
            const next4 = fullAccount.substring(4, 8);
            if (first4 === next4) {
                fullAccount = fullAccount.substring(4);
                hiddenSettlement.value = fullAccount;
            }
        }

        let branchCode = addon ? addon.innerText.replace(/[^0-9]/g, '').trim() : '';

        // If addon is '----' or not 4 digits, but full account is 15 digits, extract branch code from account
        if ((!branchCode || branchCode.length !== 4) && fullAccount.length === 15) {
            branchCode = fullAccount.substring(0, 4);
            if (addon) addon.innerText = branchCode;
        }

        const isRemoteChecked = (remoteCheckbox && remoteCheckbox.checked) || isIbft;

        if (fullAccount.length >= 8 && fullAccount.length <= 17) {
            if (isRemoteChecked) {
                // User explicitly enabled remote branch mode or IBFT
                if (remoteCheckbox) remoteCheckbox.checked = true;
                if (addon) addon.style.display = 'none';
                suffix.value = fullAccount;
                suffix.placeholder = '8 to 17-digit account (121/122/141...)';
                suffix.setAttribute('maxlength', '17');
                suffix.setAttribute('minlength', '8');
                suffix.setAttribute('pattern', '^(121|122|141)\\d{5,14}$');
                suffix.setAttribute('title', 'Settlement Account must be 8 to 17 digits starting with product code 121, 122, or 141');
            } else {
                // Local branch with branch prefix
                if (branchCode && branchCode !== '----' && fullAccount.startsWith(branchCode) && fullAccount.length > branchCode.length) {
                    if (remoteCheckbox) remoteCheckbox.checked = false;
                    if (addon) addon.style.display = '';
                    suffix.value = fullAccount.substring(branchCode.length);
                    suffix.placeholder = '11-digit account (121/122/141...)';
                    suffix.setAttribute('maxlength', '11');
                    suffix.setAttribute('minlength', '11');
                    suffix.setAttribute('pattern', '^(121|122|141)\\d{8}$');
                    suffix.setAttribute('title', 'Settlement Account must be 11 digits starting with product code 121, 122, or 141');
                } else if (fullAccount.length === 11) {
                    if (remoteCheckbox) remoteCheckbox.checked = false;
                    if (addon) addon.style.display = '';
                    suffix.value = fullAccount;
                    suffix.placeholder = '11-digit account (121/122/141...)';
                    suffix.setAttribute('maxlength', '11');
                    suffix.setAttribute('minlength', '11');
                    suffix.setAttribute('pattern', '^(121|122|141)\\d{8}$');
                    suffix.setAttribute('title', 'Settlement Account must be 11 digits starting with product code 121, 122, or 141');
                } else {
                    // Remote / direct account
                    if (remoteCheckbox) remoteCheckbox.checked = true;
                    if (addon) addon.style.display = 'none';
                    suffix.value = fullAccount;
                    suffix.placeholder = '8 to 17-digit account (121/122/141...)';
                    suffix.setAttribute('maxlength', '17');
                    suffix.setAttribute('minlength', '8');
                    suffix.setAttribute('pattern', '^(121|122|141)\\d{5,14}$');
                    suffix.setAttribute('title', 'Settlement Account must be 8 to 17 digits starting with product code 121, 122, or 141');
                }
            }
        } else {
            suffix.value = fullAccount;
        }
    }
}

// ----------------------------------------------------
// Real-time Field Validation Engine
// ----------------------------------------------------
function setupRealtimeValidation() {
    // 1. Validate on focusout (when moving to next textbox)
    document.addEventListener('focusout', function (e) {
        if (e.target && e.target.matches('input:not([type="checkbox"]):not([type="radio"]), select, textarea')) {
            e.target.dataset.touched = 'true';
            validateField(e.target);
        }
    });

    // 2. Live re-validate as user types if field was already touched/has class
    document.addEventListener('input', function (e) {
        if (e.target && e.target.matches('input:not([type="checkbox"]):not([type="radio"]), select, textarea')) {
            if (e.target.dataset.touched === 'true' || e.target.classList.contains('is-invalid') || e.target.classList.contains('is-valid')) {
                validateField(e.target);
            }
        }
    });

    // 3. Select / Date picker change
    document.addEventListener('change', function (e) {
        if (e.target && e.target.matches('select, input[type="date"]')) {
            e.target.dataset.touched = 'true';
            validateField(e.target);
        }
    });
}

// Auto-run validation listener immediately on script load
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', setupRealtimeValidation);
} else {
    setupRealtimeValidation();
}

function validateField(field) {
    if (!field || field.type === 'hidden' || field.type === 'file' || field.type === 'submit' || field.type === 'button' || field.type === 'checkbox' || field.type === 'radio') {
        return true;
    }

    const isOptional = !field.hasAttribute('required');
    const val = field.value ? field.value.trim() : '';

    // If optional and untouched/empty, clear state
    if (isOptional && val === '') {
        if (field.id === 'businessMccInput') {
            const busHidden = document.getElementById('merchantCategoryCodeHidden');
            if (busHidden) busHidden.value = '';
            lastSyncedBusinessMcc = '';
        }
        field.classList.remove('is-invalid', 'is-valid');
        clearFieldFeedback(field);
        return true;
    }

    let isValid = true;
    let errorMsg = '';

    // 0. Disallowed Settlement Account Precode Check (when invalid leading digit was stripped on input)
    if (field.id === 'settlementAccountSuffix' && field.dataset.precodeRejected === 'true') {
        delete field.dataset.precodeRejected;
        isValid = false;
        errorMsg = 'Settlement Account must start with product code 121, 122, or 141';
    }
    // 1. Required Check
    else if (field.hasAttribute('required') && val === '') {
        if (field.id && field.id.startsWith('mccInput_')) {
            const idx = parseInt(field.id.replace('mccInput_', ''), 10);
            if (terminals[idx]) {
                terminals[idx].mcc = '';
                terminals[idx]._mccManuallyEdited = true;
            }
        }
        isValid = false;
        const labelText = getFieldLabel(field);
        errorMsg = labelText ? `${labelText} is required` : 'This field is required';
    }
    // 1.1 Outlet Location Dropdown Validation
    else if (field.id === 'outletLocationInput') {
        const found = (OUTLET_LOCATIONS || []).find(l => {
            const name = (l.name || '').trim().toLowerCase();
            return name === val.toLowerCase();
        });
        if (!found) {
            isValid = false;
            errorMsg = 'Please select a valid Outlet Location from the dropdown list';
        } else {
            field.value = found.name;
        }
    }
        else if (field.id === 'spaceOwnershipInput') {
        const found = (SPACE_OWNERSHIPS || []).find(s => {
            const name = (s.name || '').trim().toLowerCase();
            return name === val.toLowerCase();
        });
        if (!found && val !== '') {
            isValid = false;
            errorMsg = 'Please select a valid Space Ownership (Owned or Rented)';
        } else if (found) {
            field.value = found.name;
        }
    }
    else if (field.id === 'otherBankPosInput') {
        const found = (OTHER_BANK_POS_OPTIONS || []).find(o => {
            const name = (o.name || '').trim().toLowerCase();
            return name === val.toLowerCase();
        });
        if (!found && val !== '') {
            isValid = false;
            errorMsg = 'Please select a valid option (Yes or No)';
        } else if (found) {
            field.value = found.name;
        }
    }
    // 2. Business Type Dropdown Validation (Must strictly match an entry in BUSINESS_TYPES)
    else if (field.id === 'businessTypeInput') {
        const found = (BUSINESS_TYPES || []).find(b => {
            const desc = (b.description || b.name || '').trim().toLowerCase();
            return desc === val.toLowerCase();
        });
        if (!found) {
            isValid = false;
            errorMsg = 'Please select a valid Business Type from the dropdown list';
        } else {
            field.value = found.description || found.name;
        }
    }
    // 3. Merchant Type Dropdown Validation (Must strictly match an entry in MERCHANT_TYPES)
    else if (field.id === 'merchantTypeInput') {
        const found = (MERCHANT_TYPES || []).find(m => {
            const name = (m.merchantType || m.name || '').trim().toLowerCase();
            return name === val.toLowerCase();
        });
        if (!found) {
            isValid = false;
            errorMsg = 'Please select a valid Merchant Type from the dropdown list';
        } else {
            field.value = found.merchantType || found.name;
        }
    }
    // 4. Payment Method Dropdown Validation (Must strictly match an entry in PAYMENT_MODES)
    else if (field.id === 'paymentMethodInput') {
        const found = (PAYMENT_MODES || []).find(p => {
            const name = (p.paymentMode || p.name || '').trim().toLowerCase();
            return name === val.toLowerCase();
        });
        if (!found) {
            isValid = false;
            errorMsg = 'Please select a valid Payment Method from the dropdown list';
        } else {
            field.value = found.paymentMode || found.name;
        }
    }
    // 5. District Dropdown Validation (Must strictly match an entry in DISTRICTS)
    else if (field.id === 'districtInput') {
        const districtHidden = document.getElementById('districtIdHidden');
        const found = (DISTRICTS || []).find(d => {
            const name = (d.districtName || d.name || '').trim().toLowerCase();
            return name === val.toLowerCase();
        });
        if (!found) {
            if (districtHidden) districtHidden.value = '';
            isValid = false;
            errorMsg = 'Please select a valid District from the dropdown list';
        } else {
            field.value = found.districtName || found.name;
            if (districtHidden) districtHidden.value = found.id;
        }
    }
    // 6. Acquiring Branch Dropdown Validation (Must strictly match an entry in BRANCHES)
    else if (field.id === 'branchInput') {
        const branchHidden = document.getElementById('branchIdHidden');
        const found = (BRANCHES || []).find(b => {
            const disp = (b.displayName || '').trim().toLowerCase();
            const bName = (b.branchName || '').trim().toLowerCase();
            const bCode = (b.branchCode || '').trim().toLowerCase();
            const q = val.toLowerCase();
            return disp === q || bName === q || bCode === q;
        });
        if (!found) {
            if (branchHidden) branchHidden.value = '';
            isValid = false;
            errorMsg = 'Please select a valid Branch from the dropdown list';
        } else {
            field.value = found.displayName;
            if (branchHidden) branchHidden.value = found.id;
        }
    }
    // 6.5 Business Merchant Category Code Validation & Sync
    else if (field.id === 'businessMccInput') {
        const busHidden = document.getElementById('merchantCategoryCodeHidden');
        const prevCode = lastSyncedBusinessMcc || getSelectedBusinessMcc();
        const q = val.toLowerCase();
        const found = (MCC_CODES || []).find(m => {
            const code = (m.code || '').trim().toLowerCase();
            const cat = (m.categoryName || '').trim().toLowerCase();
            const full = (code + ' - ' + cat).toLowerCase();
            return code === q || full === q || (q.startsWith(code) && code.length === 4);
        });
        if (!found) {
            if (busHidden) busHidden.value = '';
            lastSyncedBusinessMcc = '';
            isValid = false;
            errorMsg = 'Please select a valid Merchant Category Code from the dropdown list';
        } else {
            if (busHidden) busHidden.value = found.code;
            field.value = formatMccDisplay(found.code) || (found.code + ' - ' + (found.categoryName || ''));
            syncBusinessMccToTerminals(found.code, prevCode);
            lastSyncedBusinessMcc = found.code;
        }
    }
    // 7. Terminal MCC Dropdown Validation (Must strictly match an entry in MCC_CODES)
    else if (field.id && field.id.startsWith('mccInput_')) {
        const idx = parseInt(field.id.replace('mccInput_', ''), 10);
        const q = val.toLowerCase();
        const found = (MCC_CODES || []).find(m => {
            const code = (m.code || '').trim().toLowerCase();
            const cat = (m.categoryName || '').trim().toLowerCase();
            const full = (code + ' - ' + cat).toLowerCase();
            return code === q || full === q || (q.startsWith(code) && code.length === 4);
        });
        if (!found) {
            if (terminals[idx]) {
                terminals[idx].mcc = '';
                terminals[idx]._mccManuallyEdited = true;
            }
            isValid = false;
            errorMsg = 'Please select a valid MCC from the dropdown list';
        } else {
            if (terminals[idx]) {
                terminals[idx].mcc = found.code;
                terminals[idx]._mccManuallyEdited = (found.code !== getSelectedBusinessMcc());
            }
            field.value = formatMccDisplay(found.code) || (found.code + ' - ' + (found.categoryName || ''));
        }
    }
    // 8. Email Validation
    else if (field.type === 'email' && val !== '') {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(val)) {
            isValid = false;
            errorMsg = 'Please enter a valid email address (e.g. name@example.com)';
        }
    }
    // 9. Pattern / Regex Check (e.g. BD Mobile 01..., Postal Code 4 digits, Settlement Account)
    else if (field.getAttribute('pattern') && val !== '') {
        const pattern = new RegExp(field.getAttribute('pattern'));
        if (!pattern.test(val)) {
            isValid = false;
            errorMsg = field.getAttribute('title') || 'Invalid format';
        }
    }
    // 10. Number Min / Max Check
    else if (field.type === 'number' && val !== '') {
        const num = parseFloat(val);
        const min = field.hasAttribute('min') ? parseFloat(field.getAttribute('min')) : null;
        const max = field.hasAttribute('max') ? parseFloat(field.getAttribute('max')) : null;

        if (min !== null && num < min) {
            isValid = false;
            errorMsg = `Value cannot be less than ${min}`;
        } else if (max !== null && num > max) {
            isValid = false;
            errorMsg = `Value cannot exceed ${max}`;
        }
    }

    // 11. Special Cross-field Check: Daily Limit vs Monthly Limit
    if (field.id === 'dailyLimit' || field.name === 'dailyLimit' || field.id === 'monthlyLimit' || field.name === 'monthlyLimit') {
        const limitsOk = validateTransactionLimits();
        if (!limitsOk) {
            return false;
        }
    }

    // Apply Green / Red Styling and Error Message
    if (isValid) {
        field.classList.remove('is-invalid');
        field.classList.add('is-valid');
        field.setCustomValidity('');
        clearFieldFeedback(field);
    } else {
        field.classList.remove('is-valid');
        field.classList.add('is-invalid');
        field.setCustomValidity(errorMsg);
        setFieldFeedback(field, errorMsg);
    }

    return isValid;
}

function getFieldLabel(field) {
    const parent = field.closest('.col-12, .col-md-6, .col-md-4, .col-md-3, .col-lg-3, .col-lg-4, .col-6');
    if (parent) {
        const label = parent.querySelector('label.f-label');
        if (label) {
            return label.innerText.replace(/\*/g, '').trim();
        }
    }
    return field.getAttribute('placeholder') || '';
}

function setFieldFeedback(field, msg) {
    const feedbackDiv = getFeedbackContainer(field);
    if (feedbackDiv) {
        feedbackDiv.innerHTML = '<i class="bi bi-exclamation-circle me-1"></i> ' + msg;
        feedbackDiv.style.display = 'block';
    }
}

function clearFieldFeedback(field) {
    const feedbackDiv = getFeedbackContainer(field);
    if (feedbackDiv) {
        feedbackDiv.innerHTML = '';
        feedbackDiv.style.display = 'none';
    }
}

function getFeedbackContainer(field) {
    if (!field || field.type === 'checkbox' || field.type === 'radio') {
        return null;
    }
    const inputGroup = field.closest('.input-group') || field.closest('.mcc-search-wrap');
    const targetElement = inputGroup || field;
    const parent = targetElement.parentElement;
    if (!parent) return null;

    // Check if there is an existing feedback container in parent
    let existing = parent.querySelector('.live-feedback, .text-danger.small');
    if (existing) {
        return existing;
    }

    let feedbackDiv = document.createElement('div');
    feedbackDiv.className = 'text-danger small mt-1 live-feedback';
    targetElement.insertAdjacentElement('afterend', feedbackDiv);
    return feedbackDiv;
}

// ----------------------------------------------------
// Form Submission & Validation Handler
// ----------------------------------------------------
function prepareFormSubmission() {
    if (isFormSubmitting) {
        return false;
    }

    // 1. Validate Acknowledgment Declaration Checkbox
    const ackCheckbox = document.getElementById('acknowledgmentCheckbox');
    if (ackCheckbox && !ackCheckbox.checked) {
        alert('Please acknowledge and confirm that the provided information is correct before submitting.');
        ackCheckbox.focus();
        ackCheckbox.scrollIntoView({ behavior: 'smooth', block: 'center' });
        return false;
    }

    // 2. Validate All Fields First
    const form = document.getElementById('bqrEntryForm') || document.querySelector('form');
    let firstInvalidField = null;
    if (form) {
        const fields = form.querySelectorAll('input:not([type="hidden"]):not([type="file"]):not([type="submit"]):not([type="button"]):not([type="checkbox"]):not([type="radio"]), select, textarea');
        fields.forEach(field => {
            if (!validateField(field)) {
                if (!firstInvalidField) {
                    firstInvalidField = field;
                }
            }
        });
    }

    if (firstInvalidField) {
        firstInvalidField.focus();
        firstInvalidField.scrollIntoView({ behavior: 'smooth', block: 'center' });
        return false;
    }

    if (!validateTransactionLimits()) {
        const dailyInput = document.getElementById('dailyLimit');
        const monthlyInput = document.getElementById('monthlyLimit');
        const daily = dailyInput ? parseFloat(dailyInput.value) : 0;
        const monthly = monthlyInput ? parseFloat(monthlyInput.value) : 0;
        const targetFocus = (daily > monthly) ? monthlyInput : dailyInput;
        if (targetFocus) {
            targetFocus.focus();
            targetFocus.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
        return false;
    }

    // 2. Validate Application File
    const fileInput = document.getElementById('applicationFormFile');
    const retainedCard = document.getElementById('retainedFileCard');
    const existingCard = document.getElementById('existingFileCard');
    const hasRetainedOrExisting = (retainedCard && retainedCard.style.display !== 'none') || (existingCard && existingCard.style.display !== 'none');

    if (!hasRetainedOrExisting && fileInput && fileInput.hasAttribute('required') && (!fileInput.files || fileInput.files.length === 0)) {
        showFileError('Application Form upload is required.');
        fileInput.focus();
        return false;
    }

    // 3. Validate Terminals Count & Uniqueness
    if (terminals.length === 0) {
        alert('At least 1 terminal is required.');
        return false;
    }

    if (!validateAllTerminalMobiles()) {
        const firstInvalidMobile = document.querySelector('.terminal-mobile-input.is-invalid');
        if (firstInvalidMobile) {
            firstInvalidMobile.focus();
            firstInvalidMobile.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
        return false;
    }

    // 4. Generate Hidden Inputs for Terminals
    const hiddenContainer = document.getElementById('terminalsHiddenInputsContainer');
    if (hiddenContainer) {
        hiddenContainer.innerHTML = terminals.map((t, i) => `
            <input type="hidden" name="terminals[${i}].id" value="${t.id || ''}">
            <input type="hidden" name="terminals[${i}].terminalName" value="${(t.terminalName || '').trim()}">
            <input type="hidden" name="terminals[${i}].location" value="${(t.location || '').trim()}">
            <input type="hidden" name="terminals[${i}].terminalMobileNo" value="${(t.terminalMobileNo || '').trim()}">
            <input type="hidden" name="terminals[${i}].mcc" value="${normalizeMccCode(t.mcc) || (t.mcc || '').trim()}">
        `).join('');
    }

    // 5. Combine Settlement Account Prefix + Suffix
    const addon = document.getElementById('branchCodeAddon');
    const suffix = document.getElementById('settlementAccountSuffix');
    const hiddenSettlement = document.getElementById('settlementAccountInput');
    const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');

    if (suffix && hiddenSettlement) {
        let val = suffix.value.trim().replace(/\D/g, '');
        const isRemote = remoteCheckbox && remoteCheckbox.checked;

        if (isRemote) {
            hiddenSettlement.value = val;
        } else {
            const prefix = (addon && addon.style.display !== 'none') ? addon.innerText.replace(/[^0-9]/g, '').trim() : '';
            if (prefix && prefix !== '----') {
                if (val.length === 19 && val.startsWith(prefix + prefix)) {
                    val = val.substring(prefix.length * 2);
                } else if (val.startsWith(prefix) && val.length > prefix.length) {
                    val = val.substring(prefix.length);
                }
                suffix.value = val.substring(0, 11);
                hiddenSettlement.value = prefix + val.substring(0, 11);
            } else {
                hiddenSettlement.value = val;
            }
        }
    }

    // 6. Check Settlement Account Duplicacy Violation before submit
    if (suffix && suffix.classList.contains('is-invalid') && suffix.validationMessage.includes('already exists')) {
        alert('Cannot submit application: Settlement account already exists in another application!');
        suffix.focus();
        return false;
    }

    // 7. Double Submission Prevention: Lock and Show Spinner
    isFormSubmitting = true;
    const submitBtn = document.getElementById('submitBtn') || document.getElementById('editSubmitBtn');
    const draftBtn = document.getElementById('draftBtn') || document.getElementById('editDraftBtn');
    const activeBtn = document.activeElement;
    const isDraftClick = activeBtn && activeBtn.id && (activeBtn.id.toLowerCase().includes('draft'));

    if (isDraftClick && draftBtn) {
        draftBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span> Saving Draft...';
        draftBtn.style.pointerEvents = 'none';
        if (submitBtn) submitBtn.style.pointerEvents = 'none';
    } else if (submitBtn) {
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span> Submitting...';
        submitBtn.style.pointerEvents = 'none';
        if (draftBtn) draftBtn.style.pointerEvents = 'none';
    }

    // Safety fallback: auto-reset submitting state after 15 seconds if page hasn't navigated
    setTimeout(resetSubmittingState, 15000);

    return true;
}

function resetSubmittingState() {
    isFormSubmitting = false;
    const ackCheckbox = document.getElementById('acknowledgmentCheckbox');
    const isChecked = ackCheckbox ? ackCheckbox.checked : true;

    const actionBtns = document.querySelectorAll('#submitBtn, #editSubmitBtn, #draftBtn, #editDraftBtn');
    actionBtns.forEach(btn => {
        btn.style.pointerEvents = 'auto';
        btn.disabled = !isChecked;
        if (!isChecked) {
            btn.style.opacity = '0.55';
            btn.style.cursor = 'not-allowed';
            btn.setAttribute('title', 'Please check the declaration box above to enable this action');
        } else {
            btn.style.opacity = '1';
            btn.style.cursor = 'pointer';
            btn.removeAttribute('title');
        }
    });

    const submitBtn = document.getElementById('submitBtn') || document.getElementById('editSubmitBtn');
    const draftBtn = document.getElementById('draftBtn') || document.getElementById('editDraftBtn');
    if (submitBtn) {
        if (!submitBtn.dataset.originalHtml) {
            submitBtn.dataset.originalHtml = submitBtn.innerHTML;
        } else {
            submitBtn.innerHTML = submitBtn.dataset.originalHtml;
        }
    }
    if (draftBtn) {
        if (!draftBtn.dataset.originalHtml) {
            draftBtn.dataset.originalHtml = draftBtn.innerHTML;
        } else {
            draftBtn.innerHTML = draftBtn.dataset.originalHtml;
        }
    }
}

// Reset submitting state if restored from browser bfcache (Back/Forward Cache) or fresh DOM load
window.addEventListener('pageshow', resetSubmittingState);
document.addEventListener('DOMContentLoaded', resetSubmittingState);

// ----------------------------------------------------
// Real-time Settlement Account Duplicacy Check
// ----------------------------------------------------
let settlementAccountDebounceTimer = null;

function setupSettlementAccountDuplicacyCheck() {
    const suffixInput = document.getElementById('settlementAccountSuffix');
    const remoteCheckbox = document.getElementById('enableRemoteBranchCheckbox');
    const branchInput = document.getElementById('branchInput');

    if (!suffixInput) return;

    const triggerCheck = () => {
        if (settlementAccountDebounceTimer) clearTimeout(settlementAccountDebounceTimer);
        settlementAccountDebounceTimer = setTimeout(() => {
            validateSettlementAccountDuplicacy();
        }, 350);
    };

    suffixInput.addEventListener('input', triggerCheck);
    suffixInput.addEventListener('blur', () => {
        if (settlementAccountDebounceTimer) clearTimeout(settlementAccountDebounceTimer);
        validateSettlementAccountDuplicacy();
    });

    if (remoteCheckbox) {
        remoteCheckbox.addEventListener('change', triggerCheck);
    }
    if (branchInput) {
        branchInput.addEventListener('change', triggerCheck);
    }

    // Run initial check if field already prefilled on page load (e.g. edit page or validation reload)
    if (suffixInput.value && suffixInput.value.length === 11) {
        validateSettlementAccountDuplicacy();
    }
}

function validateSettlementAccountDuplicacy() {
    const suffixInput = document.getElementById('settlementAccountSuffix');
    const feedback = document.getElementById('settlementAccountFeedback');
    if (!suffixInput) return;

    const fullAccount = getCurrentSettlementAccount();
    const rawSuffix = suffixInput.value ? suffixInput.value.trim() : '';
    const patternStr = suffixInput.getAttribute('pattern');
    const matchesFormat = rawSuffix !== '' && (!patternStr || new RegExp(patternStr).test(rawSuffix));
    const appHidden = document.querySelector('input[name="id"], input#applicationId');
    const applicationId = appHidden ? appHidden.value : null;

    // Only check duplicacy when full length and valid product code (121/122/141) format are satisfied
    if (!fullAccount || fullAccount.length < 8 || !matchesFormat) {
        if (feedback) {
            feedback.style.display = 'none';
            feedback.innerHTML = '';
        }
        if (suffixInput.validationMessage && suffixInput.validationMessage.includes('already exists')) {
            suffixInput.setCustomValidity('');
            validateField(suffixInput);
        }
        return;
    }

    let url = `/applications/check-settlement-account?account=${encodeURIComponent(fullAccount)}`;
    if (applicationId) {
        url += `&applicationId=${encodeURIComponent(applicationId)}`;
    }

    fetch(url)
        .then(res => res.json())
        .then(data => {
            if (data.exists) {
                suffixInput.classList.add('is-invalid');
                suffixInput.classList.remove('is-valid');
                suffixInput.setCustomValidity('Settlement account already exists in another application.');
                if (feedback) {
                    feedback.className = 'text-danger small mt-1 d-flex align-items-center gap-1 fw-bold';
                    feedback.innerHTML = '<i class="bi bi-x-circle-fill text-danger"></i> Account Already exists!';
                    feedback.style.display = 'flex';
                }
            } else {
                suffixInput.setCustomValidity('');
                if (suffixInput.checkValidity()) {
                    suffixInput.classList.remove('is-invalid');
                    suffixInput.classList.add('is-valid');
                }
                if (feedback) {
                    feedback.className = 'text-success small mt-1 d-flex align-items-center gap-1 fw-semibold';
                    feedback.innerHTML = '<i class="bi bi-check-circle-fill text-success"></i> Account number is available';
                    feedback.style.display = 'flex';
                }
            }
        })
        .catch(err => {
            console.error('Settlement account check failed:', err);
        });
}

// ----------------------------------------------------
// Acknowledgment Checkbox & Action Buttons Enabler
// ----------------------------------------------------
function setupAcknowledgmentCheckbox() {
    const ackCheckbox = document.getElementById('acknowledgmentCheckbox');
    if (!ackCheckbox) return;

    // Explicitly uncheck on page load (prevents browser cache / autocomplete from auto-checking)
    ackCheckbox.checked = false;

    const actionBtns = document.querySelectorAll('#submitBtn, #editSubmitBtn, #draftBtn, #editDraftBtn');
    if (actionBtns.length === 0) return;

    function updateActionButtonsState() {
        const isChecked = ackCheckbox.checked;
        actionBtns.forEach(btn => {
            btn.disabled = !isChecked;
            btn.style.pointerEvents = 'auto';
            if (!isChecked) {
                btn.style.opacity = '0.55';
                btn.style.cursor = 'not-allowed';
                btn.setAttribute('title', 'Please check the declaration box above to enable this action');
            } else {
                btn.style.opacity = '1';
                btn.style.cursor = 'pointer';
                btn.removeAttribute('title');
            }
        });
    }

    // Set initial state (disabled by default)
    updateActionButtonsState();

    // Listen to changes
    ackCheckbox.addEventListener('change', updateActionButtonsState);
}



