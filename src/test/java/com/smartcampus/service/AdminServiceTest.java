package com.smartcampus.service;

import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdminServiceTest {

    @Test
    void claimApprovalAndRecoveryRequireTheirDedicatedWorkflows() {
        assertThrows(ValidationException.class,
                () -> AdminService.validateManualItemStatus(Item.ItemStatus.CLAIM_APPROVED));
        assertThrows(ValidationException.class,
                () -> AdminService.validateManualItemStatus(Item.ItemStatus.RECOVERED));
    }

    @Test
    void ordinaryModerationStatusesRemainAvailable() {
        assertDoesNotThrow(() -> AdminService.validateManualItemStatus(Item.ItemStatus.OPEN));
        assertDoesNotThrow(() -> AdminService.validateManualItemStatus(Item.ItemStatus.REJECTED));
        assertDoesNotThrow(() -> AdminService.validateManualItemStatus(Item.ItemStatus.CLOSED));
    }
}
