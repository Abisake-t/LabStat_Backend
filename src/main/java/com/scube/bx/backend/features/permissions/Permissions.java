package com.scube.bx.backend.features.permissions;

/**
 * Generated DO NOT MODIFY!
 * date: 2025-02-11T05:12:48.069853600Z
 */
public class Permissions {
    private Permissions() {
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.073852200Z
     */
    public static class Carrier {
        public static final String EXPORT_CARRIERS = "sandfbackend-carrier-export-carriers";

        public static final String GET_CARRIER_BY_UUID = "sandfbackend-carrier-get-carrier-by-uuid";

        public static final String GET_CARRIER_BY_NAME = "sandfbackend-carrier-get-carrier-by-name";

        public static final String CREATE_CARRIER = "sandfbackend-carrier-create-carrier";

        public static final String IMPORT_CARRIERS = "sandfbackend-carrier-import-carriers";

        public static final String PUT_CARRIER = "sandfbackend-carrier-put-carrier";

        public static final String DELETE_CARRIER = "sandfbackend-carrier-delete-carrier";

        private Carrier() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.095541100Z
     */
    public static class Customer {
        public static final String GET_ALL = "sandfbackend-customer-get-all";

        public static final String GET = "sandfbackend-customer-get";

        public static final String CREATE = "sandfbackend-customer-create";

        public static final String UPDATE = "sandfbackend-customer-update";

        public static final String DELETE = "sandfbackend-customer-delete";

        public static final String ADD_PROPOSAL = "sandfbackend-customer-add-proposal";

        private Customer() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.096542400Z
     */
    public static class EmployeeClass {
        public static final String GET = "sandfbackend-employeeclass-get";

        public static final String FULLY_RESOLVED_PROMPT = "sandfbackend-employeeclass-fully-resolved-prompt";

        public static final String UNWRAP = "sandfbackend-employeeclass-unwrap";

        public static final String PATCH = "sandfbackend-employeeclass-patch";

        public static final String DELETE = "sandfbackend-employeeclass-delete";

        private EmployeeClass() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.096542400Z
     */
    public static class Plan {
        public static final String GET_ALL = "sandfbackend-plan-get-all";

        public static final String GET = "sandfbackend-plan-get";

        public static final String GET_1 = "sandfbackend-plan-get";

        public static final String GET_V2 = "sandfbackend-plan-get-v2";

        public static final String PATCH = "sandfbackend-plan-patch";

        public static final String ADD_QUOTES = "sandfbackend-plan-add-quotes";

        public static final String PATCH_QUOTES = "sandfbackend-plan-patch-quotes";

        public static final String PATCH_QUOTES_V2 = "sandfbackend-plan-patch-quotes-v2";

        public static final String DELETE = "sandfbackend-plan-delete";

        private Plan() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.100544500Z
     */
    public static class Proposal {
        public static final String GET_ALL = "sandfbackend-proposal-get-all";

        public static final String GET = "sandfbackend-proposal-get";

        public static final String GET_V2 = "sandfbackend-proposal-get-v2";

        public static final String ADD_PLAN = "sandfbackend-proposal-add-plan";

        public static final String ADD_PLAN_V2 = "sandfbackend-proposal-add-plan-v2";

        public static final String CREATE = "sandfbackend-proposal-create";

        public static final String UPDATE = "sandfbackend-proposal-update";

        public static final String DELETE = "sandfbackend-proposal-delete";

        public static final String DOWNLOAD_ZIP = "sandfbackend-proposal-download-zip";

        private Proposal() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.100544500Z
     */
    public static class Quote {
        public static final String GET_ALL = "sandfbackend-quote-get-all";

        public static final String GET = "sandfbackend-quote-get";

        public static final String GET_V2 = "sandfbackend-quote-get-v2";

        public static final String RETRY = "sandfbackend-quote-retry";

        public static final String ANALYZE = "sandfbackend-quote-analyze";

        public static final String EXPORT_CSV = "sandfbackend-quote-export-csv";

        public static final String UPDATE = "sandfbackend-quote-update";

        public static final String DELETE = "sandfbackend-quote-delete";

        public static final String ANALYZE_INFERENCE_CONSISTENCY = "sandfbackend-quote-analyze-inference-consistency";

        public static final String GET_CONSISTENCY_RESULT = "sandfbackend-quote-get-consistency-result";

        private Quote() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.101545Z
     */
    public static class QuoteDocument {
        public static final String GET = "sandfbackend-quote-document-get";

        public static final String OCR = "sandfbackend-quote-document-ocr";

        private QuoteDocument() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.101545Z
     */
    public static class Search {
        public static final String SEARCH_PROPOSAL = "sandfbackend-search-search-proposal";

        public static final String SEARCH_CUSTOMER = "sandfbackend-search-search-customer";

        public static final String SEARCH_GLOBAL = "sandfbackend-search-search-global";

        private Search() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.101545Z
     */
    public static class Config {
        public static final String EXPORT_CONFIG = "sandfbackend-config-export-config";

        public static final String IMPORT_CONFIG = "sandfbackend-config-import-config";

        private Config() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.101545Z
     */
    public static class Inference {
        public static final String GET_BY_UUID = "sandfbackend-inference-get-by-uuid";

        public static final String UPLOAD_FILE = "sandfbackend-inference-upload-file";

        private Inference() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.101545Z
     */
    public static class Prompt {
        public static final String EXPORT_PROMPTS = "sandfbackend-prompt-export-prompts";

        public static final String GET_BY_UUID = "sandfbackend-prompt-get-by-uuid";

        public static final String GET_BY_NAME = "sandfbackend-prompt-get-by-name";

        public static final String CREATE = "sandfbackend-prompt-create";

        public static final String UPDATE = "sandfbackend-prompt-update";

        public static final String IMPORT_PROMPT = "sandfbackend-prompt-import-prompt";

        public static final String DELETE = "sandfbackend-prompt-delete";

        private Prompt() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.101545Z
     */
    public static class Ocr {
        private Ocr() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.102543Z
     */
    public static class Textract {
        public static final String GET_TEXTRACT_RESULT = "sandfbackend-textract-get-textract-result";

        private Textract() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.102543Z
     */
    public static class Permission {
        public static final String SEED_ROLES_TO_ALL_REALMS = "sandfbackend-permissions-seed-roles-to-all-realms";

        public static final String SEED_ROLES_BY_REALM = "sandfbackend-permissions-seed-roles-by-realm";

        private Permission() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.102543Z
     */
    public static class Profile {
        public static final String GET_USER_PROFILE = "sandfbackend-profile-get-user-profile";

        public static final String GET_CUSTOMER_PROFILE = "sandfbackend-profile-get-customer-profile";

        private Profile() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.102543Z
     */
    public static class JsonSchema {
        public static final String GET_ALL = "sandfbackend-json-schema-get-all";

        public static final String GET_BY_UUID = "sandfbackend-json-schema-get-by-uuid";

        public static final String GET_BY_NAME = "sandfbackend-json-schema-get-by-name";

        public static final String GET_INSTANCE_BY_NAME = "sandfbackend-json-schema-get-instance-by-name";

        public static final String CREATE = "sandfbackend-json-schema-create";

        public static final String PUT = "sandfbackend-json-schema-put";

        public static final String DELETE = "sandfbackend-json-schema-delete";

        public static final String CLEAR_ALL_CACHES = "sandfbackend-json-schema-clear-all-caches";

        private JsonSchema() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.102543Z
     */
    public static class UI {
        public static final String GET_ALL = "sandfbackend-ui-get-all";

        public static final String GET_BY_UUID = "sandfbackend-ui-get-by-uuid";

        public static final String GET_BY_NAME = "sandfbackend-ui-get-by-name";

        public static final String PUT = "sandfbackend-ui-put";

        public static final String DELETE = "sandfbackend-ui-delete";

        public static final String CLEAR_ALL_CACHES = "sandfbackend-ui-clear-all-caches";

        private UI() {
        }
    }

    /**
     * Generated DO NOT MODIFY!
     * date: 2025-02-11T05:12:48.102543Z
     */
    public static class User {
        public static final String GET = "sandfbackend-user-get";

        private User() {
        }
    }

    public static class Excel {
        public static final String MAP = "sandfbackend-excel-map";

        private Excel() {
        }
    }
}
