package com.uttarabank.bqrmerchantacquisition.inventory.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCard;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCardStatus;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineFormDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardFormDto;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.PosMachineRepository;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.SimCardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InventoryService {

    private final PosMachineRepository posMachineRepository;
    private final SimCardRepository simCardRepository;
    private final TerminalRepository terminalRepository;
    private final ApplicationRepository applicationRepository;
    @org.springframework.context.annotation.Lazy
    private final com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService workflowService;

    public Page<PosMachine> getMachines(PosMachineStatus status, String search, Pageable pageable) {
        return posMachineRepository.searchMachines(status, search, pageable);
    }

    public Page<SimCard> getSimCards(SimCardStatus status, String operator, String search, Pageable pageable) {
        return simCardRepository.searchSimCards(status, operator, search, pageable);
    }

    public List<PosMachine> getAvailableMachines() {
        return posMachineRepository.findByStatus(PosMachineStatus.IN_STOCK);
    }

    public List<SimCard> getAvailableSimCards() {
        return simCardRepository.findByStatus(SimCardStatus.IN_STOCK);
    }

    @Transactional
    public PosMachine createPosMachine(PosMachineFormDto dto, String username) {
        if (posMachineRepository.existsBySerialNumber(dto.getSerialNumber())) {
            throw new IllegalArgumentException("POS Machine with serial number " + dto.getSerialNumber() + " already exists");
        }

        PosMachine machine = PosMachine.builder()
                .serialNumber(dto.getSerialNumber().trim())
                .modelName(dto.getModelName().trim())
                .brand(dto.getBrand() != null ? dto.getBrand().trim() : null)
                .posType(dto.getPosType())
                .status(dto.getStatus() != null ? dto.getStatus() : PosMachineStatus.IN_STOCK)
                .remarks(dto.getRemarks())
                .createdBy(username)
                .build();

        return posMachineRepository.save(machine);
    }

    @Transactional
    public SimCard createSimCard(SimCardFormDto dto, String username) {
        if (simCardRepository.existsByMobileNumber(dto.getMobileNumber())) {
            throw new IllegalArgumentException("SIM Card with mobile number " + dto.getMobileNumber() + " already exists");
        }
        if (simCardRepository.existsByIccid(dto.getIccid())) {
            throw new IllegalArgumentException("SIM Card with ICCID " + dto.getIccid() + " already exists");
        }

        SimCard simCard = SimCard.builder()
                .mobileNumber(dto.getMobileNumber().trim())
                .iccid(dto.getIccid().trim())
                .operator(dto.getOperator().trim().toUpperCase())
                .status(dto.getStatus() != null ? dto.getStatus() : SimCardStatus.IN_STOCK)
                .remarks(dto.getRemarks())
                .createdBy(username)
                .build();

        return simCardRepository.save(simCard);
    }

    @Transactional
    public void allocateHardwareToTerminal(Long terminalId, Long posMachineId, Long simCardId, String username) {
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));
        if (terminal.getPosMachine() != null) {
            throw new IllegalStateException("This terminal already has POS Machine " + terminal.getPosMachine().getSerialNumber() + " assigned.");
        }
        if (terminal.getStatus() == TerminalStatus.PENDING_APPROVAL
                || terminal.getStatus() == TerminalStatus.AUTHORIZED_BY_BRANCH
                || terminal.getStatus() == TerminalStatus.REJECTED) {
            throw new IllegalStateException("Terminal must be approved before POS hardware can be assigned.");
        }

        PosMachine machine = posMachineRepository.findById(posMachineId)
                .orElseThrow(() -> new IllegalArgumentException("POS Machine not found: " + posMachineId));

        if (machine.getStatus() != PosMachineStatus.IN_STOCK) {
            throw new IllegalStateException("POS Machine is not available in stock");
        }

        machine.setStatus(PosMachineStatus.ALLOCATED);
        machine.setAllocatedTerminal(terminal);
        machine.setUpdatedBy(username);

        if (simCardId != null) {
            SimCard sim = simCardRepository.findById(simCardId)
                    .orElseThrow(() -> new IllegalArgumentException("SIM Card not found: " + simCardId));

            if (sim.getStatus() != SimCardStatus.IN_STOCK) {
                throw new IllegalStateException("SIM Card is not available in stock");
            }

            sim.setStatus(SimCardStatus.ALLOCATED);
            sim.setAllocatedPosMachine(machine);
            sim.setUpdatedBy(username);
            machine.setAllocatedSimCard(sim);
            simCardRepository.save(sim);
        } else if (machine.getAllocatedSimCard() != null) {
            SimCard boundSim = machine.getAllocatedSimCard();
            boundSim.setStatus(SimCardStatus.ALLOCATED);
            boundSim.setAllocatedPosMachine(machine);
            boundSim.setUpdatedBy(username);
            simCardRepository.save(boundSim);
        }

        posMachineRepository.save(machine);
        terminal.setPosMachine(machine);
        terminal.setStatus(TerminalStatus.DISPATCHED);
        terminal.setDispatchedAt(java.time.LocalDateTime.now());
        terminal.setDispatchedBy(username);
        terminalRepository.save(terminal);

        Application application = terminal.getApplication();
        if (application != null) {
            workflowService.recomputeApplicationStatus(application);
            workflowService.advanceProcessingSubStatusByUsername(
                    application,
                    com.uttarabank.bqrmerchantacquisition.domain.application.ProcessingSubStatus.MACHINE_DISPATCHED_TO_BRANCH,
                    "POS Machine " + machine.getSerialNumber() + " dispatched to branch for terminal " + terminal.getTerminalName(),
                    username
            );
            applicationRepository.save(application);
        }

        log.info("Successfully allocated POS Machine {} and SIM {} to Terminal {} and dispatched to branch",
                machine.getSerialNumber(), simCardId, terminalId);
    }

    @Transactional
    public void bindSimToMachine(Long posMachineId, Long simCardId, String username) {
        PosMachine machine = posMachineRepository.findById(posMachineId)
                .orElseThrow(() -> new IllegalArgumentException("POS Machine not found: " + posMachineId));
        SimCard sim = simCardRepository.findById(simCardId)
                .orElseThrow(() -> new IllegalArgumentException("SIM Card not found: " + simCardId));

        if (machine.getStatus() != PosMachineStatus.IN_STOCK) {
            throw new IllegalStateException("POS Machine is not in stock");
        }
        if (sim.getStatus() != SimCardStatus.IN_STOCK) {
            throw new IllegalStateException("SIM Card is not in stock");
        }

        // If machine previously had another SIM, unbind it
        if (machine.getAllocatedSimCard() != null) {
            SimCard oldSim = machine.getAllocatedSimCard();
            oldSim.setAllocatedPosMachine(null);
            oldSim.setUpdatedBy(username);
            simCardRepository.save(oldSim);
        }

        machine.setAllocatedSimCard(sim);
        machine.setUpdatedBy(username);
        posMachineRepository.save(machine);

        sim.setAllocatedPosMachine(machine);
        sim.setUpdatedBy(username);
        simCardRepository.save(sim);

        log.info("Bound SIM {} to POS Machine {}", sim.getMobileNumber(), machine.getSerialNumber());
    }

    @Transactional
    public void unbindSimFromMachine(Long posMachineId, String username) {
        PosMachine machine = posMachineRepository.findById(posMachineId)
                .orElseThrow(() -> new IllegalArgumentException("POS Machine not found: " + posMachineId));
        if (machine.getAllocatedSimCard() != null) {
            SimCard sim = machine.getAllocatedSimCard();
            sim.setAllocatedPosMachine(null);
            sim.setUpdatedBy(username);
            simCardRepository.save(sim);

            machine.setAllocatedSimCard(null);
            machine.setUpdatedBy(username);
            posMachineRepository.save(machine);

            log.info("Unbound SIM {} from POS Machine {}", sim.getMobileNumber(), machine.getSerialNumber());
        }
    }

    @Transactional
    public void assignPosToTerminal(Long terminalId, Long posMachineId, String username) {
        allocateHardwareToTerminal(terminalId, posMachineId, null, username);
    }

    public long getTotalMachines() {
        return posMachineRepository.count();
    }

    public long getAvailableMachinesCount() {
        return posMachineRepository.countByStatus(PosMachineStatus.IN_STOCK);
    }

    public long getAllocatedMachinesCount() {
        return posMachineRepository.countByStatus(PosMachineStatus.ALLOCATED);
    }

    public long getTotalSimCards() {
        return simCardRepository.count();
    }

    public long getAvailableSimCardsCount() {
        return simCardRepository.countByStatus(SimCardStatus.IN_STOCK);
    }
}

