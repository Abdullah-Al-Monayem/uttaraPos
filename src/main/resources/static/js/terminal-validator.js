/**
 * Shared Bangladeshi Terminal Mobile Validator & Uniqueness Checker
 * POS Management System
 */
const TerminalMobileValidator = (function () {
    const BD_MOBILE_REGEX = /^01[3-9]\d{8}$/;
    const dbCheckTimers = {};

    /**
     * Sanitizes input to numeric digits only.
     */
    function sanitize(input) {
        if (!input) return '';
        input.value = input.value.replace(/[^0-9]/g, '');
        return input.value;
    }

    /**
     * Validates BD mobile number format locally.
     * Returns: { valid: boolean, empty: boolean, message: string, iconClass: string }
     */
    function validateFormat(val) {
        if (!val || val.length === 0) {
            return { valid: false, empty: true, message: '', iconClass: '' };
        }
        if (val.length < 11) {
            return {
                valid: false,
                empty: false,
                message: `Exactly 11 digits required (${val.length}/11).`,
                iconClass: 'bi bi-exclamation-circle-fill'
            };
        }
        if (val.length === 11 && !BD_MOBILE_REGEX.test(val)) {
            return {
                valid: false,
                empty: false,
                message: 'Must be a valid BD number (e.g. 017XXXXXXXX).',
                iconClass: 'bi bi-exclamation-circle-fill'
            };
        }
        return { valid: true, empty: false, message: '', iconClass: '' };
    }

    /**
     * Performs debounced AJAX check against the backend endpoint.
     */
    function checkDatabase(mobile, options, callback) {
        if (!mobile || mobile.length !== 11) return;

        const opts = options || {};
        const timerKey = opts.timerKey || 'default';
        const terminalId = opts.terminalId || null;
        const applicationId = opts.applicationId || null;
        const settlementAccount = opts.settlementAccount || null;

        if (dbCheckTimers[timerKey]) {
            clearTimeout(dbCheckTimers[timerKey]);
        }

        dbCheckTimers[timerKey] = setTimeout(() => {
            let url = `/applications/check-terminal-mobile?mobile=${encodeURIComponent(mobile)}`;
            if (terminalId) url += `&terminalId=${encodeURIComponent(terminalId)}`;
            if (applicationId) url += `&applicationId=${encodeURIComponent(applicationId)}`;
            if (settlementAccount) url += `&settlementAccount=${encodeURIComponent(settlementAccount)}`;

            fetch(url)
                .then(res => res.json())
                .then(data => {
                    if (typeof callback === 'function') {
                        callback(data.exists, data);
                    }
                })
                .catch(err => {
                    console.warn('Terminal mobile DB uniqueness check failed:', err);
                });
        }, 200);
    }

    return {
        BD_MOBILE_REGEX,
        sanitize,
        validateFormat,
        checkDatabase
    };
})();
