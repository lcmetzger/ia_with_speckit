# Checklist: Requisitos de Upload/Download de Imagens de Produtos

**Purpose**: Validar qualidade, completude e clareza dos requisitos para funcionalidade de upload e download de imagens de produtos  
**Created**: 2026-01-27  
**Feature**: [spec.md](../spec.md) - User Stories 5 e 6, FR-019 a FR-031

## Requirement Completeness

- [ ] CHK001 - Are image upload endpoint requirements specified with HTTP method, path, and request format? [Completeness, Spec §FR-019]
- [ ] CHK002 - Are image download endpoint requirements specified with HTTP method, path, and response format? [Completeness, Spec §FR-022]
- [ ] CHK003 - Are all three validation methods (Content-Type, file extension, magic bytes) explicitly required for image format validation? [Completeness, Spec §FR-020, FR-029]
- [ ] CHK004 - Is the maximum file size (5MB) quantified with specific unit and value? [Completeness, Spec §FR-021]
- [ ] CHK005 - Are requirements defined for automatic directory creation timing (initialization vs first upload)? [Completeness, Spec §FR-024, FR-030]
- [ ] CHK006 - Are requirements specified for image file naming convention based on product ID? [Completeness, Spec §FR-024]
- [ ] CHK007 - Are requirements defined for updating product entity with image path/reference after upload? [Completeness, Spec §FR-025]
- [ ] CHK008 - Are requirements specified for including image download link in HATEOAS responses? [Completeness, Gap]
- [ ] CHK009 - Are error response requirements defined for all failure scenarios (invalid format, size exceeded, product not found, storage full)? [Completeness, Spec §FR-020, FR-021, FR-023, FR-027]

## Requirement Clarity

- [ ] CHK010 - Is "magic bytes" (file signature) validation method clearly defined with specific byte patterns for JPEG and PNG? [Clarity, Spec §FR-029]
- [ ] CHK011 - Is the image storage location (filesystem local directory) explicitly specified with path structure? [Clarity, Spec §FR-024]
- [ ] CHK012 - Are Content-Type values explicitly specified for both upload validation and download response (image/jpeg, image/png)? [Clarity, Spec §FR-020, FR-022]
- [ ] CHK013 - Is "replacing existing image" behavior clearly defined (what happens to old file, when removal occurs)? [Clarity, Spec §FR-026, FR-028]
- [ ] CHK014 - Is the error 507 (Insufficient Storage) condition clearly defined (how to detect filesystem full condition)? [Clarity, Spec §FR-027]
- [ ] CHK015 - Are the specific error messages for invalid format and size exceeded documented in requirements? [Clarity, Spec §FR-020, FR-021]
- [ ] CHK016 - Is the behavior when previous image removal fails clearly specified (continue with new upload, log warning)? [Clarity, Spec §FR-028]

## Requirement Consistency

- [ ] CHK017 - Are image format requirements consistent between upload validation (FR-020) and download response (FR-022)? [Consistency, Spec §FR-020, FR-022]
- [ ] CHK018 - Are error response formats consistent with RFC 7807 Problem Details across all image-related error scenarios? [Consistency, Spec §FR-011]
- [ ] CHK019 - Are HATEOAS link requirements for image download consistent with other resource links in the API? [Consistency, Spec §FR-010]
- [ ] CHK020 - Is the image path storage requirement consistent between entity field (caminhoImagem) and filesystem location? [Consistency, Spec §FR-024, FR-025]

## Acceptance Criteria Quality

- [ ] CHK021 - Can image upload success criteria (SC-011: under 1 second) be objectively measured and validated? [Measurability, Spec §SC-011]
- [ ] CHK022 - Can image download success criteria (SC-012: under 500ms) be objectively measured and validated? [Measurability, Spec §SC-012]
- [ ] CHK023 - Are acceptance criteria defined for image format validation (all three methods: Content-Type, extension, magic bytes)? [Acceptance Criteria, Spec §FR-020, FR-029]
- [ ] CHK024 - Are acceptance criteria defined for file size validation (exact 5MB limit or 5MB inclusive)? [Acceptance Criteria, Spec §FR-021]
- [ ] CHK025 - Are acceptance criteria defined for successful image replacement (old file removed, new file saved, product updated)? [Acceptance Criteria, Spec §FR-026]

## Scenario Coverage

- [ ] CHK026 - Are requirements defined for primary scenario: successful upload of valid JPEG image? [Coverage, Spec §User Story 5]
- [ ] CHK027 - Are requirements defined for primary scenario: successful upload of valid PNG image? [Coverage, Spec §User Story 5]
- [ ] CHK028 - Are requirements defined for primary scenario: successful download of existing product image? [Coverage, Spec §User Story 6]
- [ ] CHK029 - Are requirements defined for alternate scenario: replacing existing product image with new upload? [Coverage, Spec §FR-026]
- [ ] CHK030 - Are requirements defined for exception scenario: upload with invalid file format (not JPEG/PNG)? [Coverage, Spec §FR-020, Edge Cases]
- [ ] CHK031 - Are requirements defined for exception scenario: upload with file size exceeding 5MB limit? [Coverage, Spec §FR-021, Edge Cases]
- [ ] CHK032 - Are requirements defined for exception scenario: upload for non-existent product? [Coverage, Spec §User Story 5]
- [ ] CHK033 - Are requirements defined for exception scenario: download when product has no image? [Coverage, Spec §FR-023, User Story 6]
- [ ] CHK034 - Are requirements defined for exception scenario: download for non-existent product? [Coverage, Spec §User Story 6]
- [ ] CHK035 - Are requirements defined for exception scenario: filesystem full during upload? [Coverage, Spec §FR-027, Edge Cases]
- [ ] CHK036 - Are requirements defined for exception scenario: failure to remove previous image during replacement? [Coverage, Spec §FR-028, Edge Cases]

## Edge Case Coverage

- [ ] CHK037 - Are requirements defined for edge case: image file with correct extension but wrong Content-Type? [Edge Case, Spec §FR-020, FR-029]
- [ ] CHK038 - Are requirements defined for edge case: image file with correct Content-Type but wrong magic bytes (file type spoofing)? [Edge Case, Spec §FR-029]
- [ ] CHK039 - Are requirements defined for edge case: image file exactly at 5MB size limit (inclusive or exclusive)? [Edge Case, Spec §FR-021]
- [ ] CHK040 - Are requirements defined for edge case: concurrent uploads of images for the same product? [Edge Case, Gap]
- [ ] CHK041 - Are requirements defined for edge case: product deactivation with associated image (image preservation)? [Edge Case, Spec §FR-031]
- [ ] CHK042 - Are requirements defined for edge case: directory creation failure (permissions, disk space) during first upload? [Edge Case, Gap]
- [ ] CHK043 - Are requirements defined for edge case: image file corruption or unreadable file during download? [Edge Case, Gap]
- [ ] CHK044 - Are requirements defined for edge case: product ID format validation (must be valid UUID) for image endpoints? [Edge Case, Gap]

## Non-Functional Requirements

- [ ] CHK045 - Are performance requirements quantified for image upload operation (SC-011: under 1 second)? [NFR, Spec §SC-011]
- [ ] CHK046 - Are performance requirements quantified for image download operation (SC-012: under 500ms)? [NFR, Spec §SC-012]
- [ ] CHK047 - Are security requirements defined for preventing malicious file uploads (magic bytes validation)? [Security, Spec §FR-029]
- [ ] CHK048 - Are storage requirements defined for image file retention (how long images are kept, cleanup strategy)? [Storage, Gap]
- [ ] CHK049 - Are logging requirements defined for image upload/download operations (correlation IDs, execution times)? [Observability, Spec §NFR-001]

## Dependencies & Assumptions

- [ ] CHK050 - Is the assumption that filesystem has sufficient space for image storage documented and validated? [Assumption, Spec §FR-027]
- [ ] CHK051 - Is the dependency on filesystem write permissions for image directory documented? [Dependency, Gap]
- [ ] CHK052 - Is the assumption that product entity exists before image upload documented? [Assumption, Spec §FR-019]
- [ ] CHK053 - Are external dependencies (if any) for image processing or validation documented? [Dependency, Gap]

## Ambiguities & Conflicts

- [ ] CHK054 - Is there ambiguity in the requirement for automatic directory creation timing (initialization vs first upload)? [Ambiguity, Spec §FR-030]
- [ ] CHK055 - Is there conflict between error 404 requirements for "product not found" vs "product has no image" scenarios? [Conflict, Spec §FR-023]
- [ ] CHK056 - Is the term "magic bytes" clearly defined or does it require clarification? [Ambiguity, Spec §FR-029]
- [ ] CHK057 - Is the image file naming convention clearly specified (extension preservation vs normalization)? [Ambiguity, Spec §FR-024]

## Traceability

- [ ] CHK058 - Are all image-related functional requirements (FR-019 to FR-031) traceable to user stories (US-5, US-6)? [Traceability]
- [ ] CHK059 - Are all image-related acceptance scenarios traceable to functional requirements? [Traceability]
- [ ] CHK060 - Are image-related edge cases traceable to functional requirements or explicitly marked as gaps? [Traceability]
