package com.uttarabank.bqrmerchantacquisition.posterminal;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.inventory.controller.InventoryController;
import com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryService;
import com.uttarabank.bqrmerchantacquisition.domain.requisition.RequisitionStatus;
import com.uttarabank.bqrmerchantacquisition.domain.requisition.RollPaperRequisition;
import com.uttarabank.bqrmerchantacquisition.posterminal.controller.PosTerminalController;
import com.uttarabank.bqrmerchantacquisition.posterminal.service.PosTerminalService;
import com.uttarabank.bqrmerchantacquisition.requisition.controller.RequisitionController;
import com.uttarabank.bqrmerchantacquisition.requisition.repository.RollPaperRequisitionRepository;
import com.uttarabank.bqrmerchantacquisition.requisition.service.RequisitionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PosTerminalGranularAccessTest {

    @Mock
    private TerminalRepository terminalRepository;

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private ApplicationWorkflowService workflowService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private PosTerminalService posTerminalService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private InventoryService inventoryService;

    @Mock
    private RequisitionService requisitionService;

    @Mock
    private RollPaperRequisitionRepository requisitionRepository;

    @Test
    void controllersUseGranularAuthoritiesAndNoHardcodedHasRole() {
        for (Class<?> controllerClass : List.of(
                PosTerminalController.class,
                InventoryController.class,
                RequisitionController.class)) {
            for (Method method : controllerClass.getDeclaredMethods()) {
                PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
                if (preAuthorize != null) {
                    assertThat(preAuthorize.value())
                            .as("Controller %s.%s should not hardcode hasRole/hasAnyRole", controllerClass.getSimpleName(), method.getName())
                            .doesNotContain("hasRole(")
                            .doesNotContain("hasAnyRole(");
                }
            }
        }
    }

    @Test
    void posTerminalAndRequisitionControllersRequireGranularAuthorities() throws NoSuchMethodException {
        PreAuthorize receiveAuth = PosTerminalController.class
                .getDeclaredMethod("confirmReceipt", Long.class, Principal.class,
                        org.springframework.web.servlet.mvc.support.RedirectAttributes.class, String.class)
                .getAnnotation(PreAuthorize.class);
        PreAuthorize uploadAuth = PosTerminalController.class
                .getDeclaredMethod("uploadAcknowledgment", Long.class,
                        org.springframework.web.multipart.MultipartFile.class, Principal.class,
                        org.springframework.web.servlet.mvc.support.RedirectAttributes.class, String.class)
                .getAnnotation(PreAuthorize.class);
        PreAuthorize activateAuth = PosTerminalController.class
                .getDeclaredMethod("activateTerminal", Long.class, Principal.class,
                        org.springframework.web.servlet.mvc.support.RedirectAttributes.class, String.class)
                .getAnnotation(PreAuthorize.class);
        PreAuthorize reqReceiveAuth = RequisitionController.class
                .getDeclaredMethod("receiveRequisition", Long.class, String.class, Principal.class,
                        org.springframework.web.servlet.mvc.support.RedirectAttributes.class)
                .getAnnotation(PreAuthorize.class);

        assertThat(receiveAuth.value()).contains("POS_RECEIVE");
        assertThat(uploadAuth.value()).contains("POS_ACK_UPLOAD");
        assertThat(activateAuth.value()).contains("POS_ACTIVATE");
        assertThat(reqReceiveAuth.value()).contains("REQUISITION_RECEIVE");
    }

    @Test
    void branchReceiveScopesToAssignedBranchAndPopulatesPosAndRollPaperModel() {
        Branch branch = Branch.builder().id(12L).branchCode("1012").branchName("Motijheel Branch").build();
        Role makerRole = Role.builder().id(3L).name("BRANCH_MAKER").build();
        User branchMaker = User.builder()
                .id(7L)
                .employeeId("maker1")
                .role(makerRole)
                .branch(branch)
                .build();

        PosTerminalService localService = new PosTerminalService(terminalRepository, applicationRepository, workflowService, auditService);
        PosTerminalController controller = new PosTerminalController(localService, userRepository, branchRepository, inventoryService, requisitionService);

        when(userRepository.findByEmployeeId("maker1")).thenReturn(Optional.of(branchMaker));
        when(terminalRepository.searchBranchReceiveTerminals(eq(12L), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(terminalRepository.countByBranchAndStatus(12L, TerminalStatus.DISPATCHED)).thenReturn(3L);
        when(terminalRepository.countByBranchAndStatus(12L, TerminalStatus.RECEIVED_BY_BRANCH)).thenReturn(2L);
        when(terminalRepository.countByBranchAndStatus(12L, TerminalStatus.ACKNOWLEDGMENT_UPLOADED)).thenReturn(1L);
        when(terminalRepository.countByBranchAndStatus(12L, TerminalStatus.QR_CODE_DOWNLOADED)).thenReturn(4L);
        when(requisitionService.searchBranchReceiveRequisitions(eq(12L), eq("Apex"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(requisitionService.getDispatchedCount(12L)).thenReturn(2L);

        Model model = new ConcurrentModel();
        String view = controller.branchReceive("roll-paper", "ACTIONABLE", "Apex", 0, 0, () -> "maker1", model);

        assertThat(view).isEqualTo("posterminal/branch-receive");
        assertThat(model.getAttribute("activeMenu")).isEqualTo("pos-branch-receive");
        assertThat(model.getAttribute("activeTab")).isEqualTo("roll-paper");
        assertThat(model.getAttribute("rollPaperDispatchedCount")).isEqualTo(2L);
        assertThat(model.getAttribute("isBranchUser")).isEqualTo(true);
        assertThat(model.getAttribute("userBranchName")).isEqualTo("Motijheel Branch");
        assertThat(model.getAttribute("stage")).isEqualTo("ACTIONABLE");
        verify(terminalRepository).searchBranchReceiveTerminals(
                eq(12L),
                eq(List.of(TerminalStatus.DISPATCHED, TerminalStatus.RECEIVED_BY_BRANCH)),
                eq("Apex"),
                any(Pageable.class));
        verify(requisitionService).searchBranchReceiveRequisitions(eq(12L), eq("Apex"), any(Pageable.class));
    }

    @Test
    void verifyBranchAccessBlocksCrossBranchIdorAndAllowsSameBranch() {
        Branch ownBranch = Branch.builder().id(10L).branchCode("1010").branchName("Dilkusha").build();
        Branch otherBranch = Branch.builder().id(20L).branchCode("1020").branchName("Gulshan").build();
        Role checkerRole = Role.builder().id(4L).name("BRANCH_CHECKER").build();
        User branchUser = User.builder().id(11L).employeeId("checker1").role(checkerRole).branch(ownBranch).build();

        Application ownApp = Application.builder().id(100L).branch(ownBranch).build();
        Application otherApp = Application.builder().id(200L).branch(otherBranch).build();
        Terminal ownTerminal = Terminal.builder().id(500L).application(ownApp).build();
        Terminal otherTerminal = Terminal.builder().id(600L).application(otherApp).build();

        when(terminalRepository.findById(500L)).thenReturn(Optional.of(ownTerminal));
        when(terminalRepository.findById(600L)).thenReturn(Optional.of(otherTerminal));

        posTerminalService.verifyBranchAccess(500L, branchUser);
        assertThatThrownBy(() -> posTerminalService.verifyBranchAccess(600L, branchUser))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void confirmRollPaperDeliveryUpdatesStatusToDeliveredAndBlocksCrossBranch() {
        Branch ownBranch = Branch.builder().id(10L).branchCode("1010").branchName("Dilkusha").build();
        Branch otherBranch = Branch.builder().id(20L).branchCode("1020").branchName("Gulshan").build();
        Role makerRole = Role.builder().id(3L).name("BRANCH_MAKER").build();
        User branchMaker = User.builder().id(7L).employeeId("maker1").role(makerRole).branch(ownBranch).build();

        RollPaperRequisition ownReq = RollPaperRequisition.builder()
                .id(1L).requisitionNo("REQ-1").branch(ownBranch).status(RequisitionStatus.DISPATCHED).build();
        RollPaperRequisition otherReq = RollPaperRequisition.builder()
                .id(2L).requisitionNo("REQ-2").branch(otherBranch).status(RequisitionStatus.DISPATCHED).build();

        RequisitionService realReqService = new RequisitionService(requisitionRepository, userRepository, applicationRepository, terminalRepository);
        when(userRepository.findByEmployeeId("maker1")).thenReturn(Optional.of(branchMaker));
        when(requisitionRepository.findById(1L)).thenReturn(Optional.of(ownReq));
        when(requisitionRepository.findById(2L)).thenReturn(Optional.of(otherReq));
        when(requisitionRepository.save(any(RollPaperRequisition.class))).thenAnswer(inv -> inv.getArgument(0));

        RollPaperRequisition delivered = realReqService.confirmDeliveryByBranch(1L, "maker1");
        assertThat(delivered.getStatus()).isEqualTo(RequisitionStatus.DELIVERED);
        assertThat(delivered.getCheckerUser()).isEqualTo(branchMaker);

        assertThatThrownBy(() -> realReqService.confirmDeliveryByBranch(2L, "maker1"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void confirmReceiptSanitizesReturnUrl() {
        PosTerminalService localService = org.mockito.Mockito.mock(PosTerminalService.class);
        PosTerminalController controller = new PosTerminalController(localService, userRepository, branchRepository, inventoryService, requisitionService);

        String safeRedirect = controller.confirmReceipt(5L, () -> "maker1", new RedirectAttributesModelMap(), "/pos-terminals/branch-receive");
        String unsafeRedirect = controller.confirmReceipt(5L, () -> "maker1", new RedirectAttributesModelMap(), "//evil.example/phish");

        assertThat(safeRedirect).isEqualTo("redirect:/pos-terminals/branch-receive");
        assertThat(unsafeRedirect).isEqualTo("redirect:/pos-terminals");
    }

    @Test
    void templatesContainCsrfInputsEqualCardsRollPaperReceiveAndNoScrollCss() throws Exception {
        String inventoryHtml = Files.readString(Path.of("src/main/resources/templates/inventory/index.html"));
        String posIndexHtml = Files.readString(Path.of("src/main/resources/templates/posterminal/index.html"));
        String branchReceiveHtml = Files.readString(Path.of("src/main/resources/templates/posterminal/branch-receive.html"));
        String requisitionHtml = Files.readString(Path.of("src/main/resources/templates/requisition/index.html"));
        String appViewHtml = Files.readString(Path.of("src/main/resources/templates/application/view.html"));
        String zonesHtml = Files.readString(Path.of("src/main/resources/templates/zones/index.html"));
        String footerHtml = Files.readString(Path.of("src/main/resources/templates/layout/footer.html"));
        String sidebarHtml = Files.readString(Path.of("src/main/resources/templates/layout/sidebar.html"));

        assertThat(inventoryHtml).contains("<form id=\"bindSimForm\" method=\"post\">")
                .contains("th:name=\"${_csrf.parameterName}\"");
        assertThat(posIndexHtml).contains("<form id=\"uploadAckForm\" method=\"post\" enctype=\"multipart/form-data\">")
                .contains("th:name=\"${_csrf.parameterName}\"")
                .contains("pos-terminals-table-wrap")
                .contains("table-layout: fixed;");
        assertThat(branchReceiveHtml).contains("Branch POS Receive")
                .contains("row-cols-xl-6 g-3 mb-4 align-items-stretch")
                .contains("tab='roll-paper'")
                .contains("/requisitions/{id}/receive")
                .contains("th:name=\"${_csrf.parameterName}\"");
        assertThat(requisitionHtml).contains("/requisitions/{id}/receive");
        assertThat(appViewHtml).contains("th:name=\"${_csrf.parameterName}\"");
        assertThat(zonesHtml).contains("<form id=\"deleteZoneForm\" method=\"post\">")
                .contains("th:name=\"${_csrf.parameterName}\"");
        assertThat(footerHtml).contains("ensureCsrfInput");
        assertThat(sidebarHtml).contains("/pos-terminals/branch-receive")
                .contains("Branch POS Receive")
                .contains("REQUISITION_RECEIVE");
    }
}
