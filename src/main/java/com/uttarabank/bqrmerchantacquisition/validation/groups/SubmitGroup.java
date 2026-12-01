package com.uttarabank.bqrmerchantacquisition.validation.groups;

/**
 * Bean Validation group applied on final submission and resubmission of merchant applications.
 * Draft saves validate only the {@link jakarta.validation.groups.Default} group so incomplete
 * drafts can be saved while still enforcing format and length constraints on non-empty fields.
 */
public interface SubmitGroup {
}
