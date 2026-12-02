/**
 * Uttara Bank PLC - POS Management System
 * Universal Searchable Dropdowns Controller
 * 
 * Replaces native selects across the entire site with high-performance,
 * accessible, unified Search-and-Select dropdowns with full keyboard navigation:
 *   - ArrowDown: Highlights next visible option and scrolls into view
 *   - ArrowUp: Highlights previous visible option and scrolls into view
 *   - Enter: Selects currently highlighted option, dispatches change event, closes dropdown
 *   - Escape: Closes dropdown and returns focus to trigger
 *   - Real-time instant search filtering across option text, codes, and metadata
 *   - Two-way automatic synchronization with native select element (programmatic value changes & dynamic options)
 */

(function (window, document) {
    'use strict';

    if (window.PosDropdownsInitialized) return;
    window.PosDropdownsInitialized = true;

    // SVG icons (Self-contained vector SVGs)
    const SVG_CHEVRON_DOWN = `<svg class="searchable-select-arrow" xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"></polyline></svg>`;
    const SVG_SEARCH = `<svg class="searchable-select-search-icon" xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"></circle><line x1="21" y1="21" x2="16.65" y2="16.65"></line></svg>`;
    const SVG_CLEAR = `<svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>`;
    const SVG_CHECK = `<svg class="searchable-select-check" xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"></polyline></svg>`;

    function escapeHtml(str) {
        if (!str) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#039;');
    }

    function singularizeWord(word) {
        if (!word) return '';
        const w = word.trim().toLowerCase();
        if (w === 'branches') return 'branch';
        if (w === 'zones') return 'zone';
        if (w === 'roles') return 'role';
        if (w === 'statuses') return 'status';
        if (w === 'users') return 'user';
        if (w === 'actions') return 'action';
        if (w === 'categories') return 'category';
        if (w === 'priorities') return 'priority';
        if (w === 'operators') return 'operator';
        if (w === 'machines' || w === 'terminals') return 'terminal';
        return w.replace(/s$/, '');
    }

    function resolveSearchPlaceholder(select, wrap) {
        if (select.getAttribute('data-search-placeholder')) {
            return select.getAttribute('data-search-placeholder');
        }
        if (wrap && wrap.getAttribute('data-search-placeholder')) {
            return wrap.getAttribute('data-search-placeholder');
        }

        const nameAttr = (select.getAttribute('name') || select.getAttribute('id') || '').toLowerCase();
        if (nameAttr.includes('branch')) return 'Search branch name or code...';
        if (nameAttr.includes('zone')) return 'Search zone name or code...';
        if (nameAttr.includes('role')) return 'Search role...';
        if (nameAttr.includes('user')) return 'Search user...';
        if (nameAttr.includes('status')) return 'Search status...';
        if (nameAttr.includes('category')) return 'Search category...';
        if (nameAttr.includes('priority')) return 'Search priority...';
        if (nameAttr.includes('operator')) return 'Search operator...';

        const parentFormGroup = select.closest('.mb-3, .mb-2, .form-group, .col, [class*="col-"]');
        if (parentFormGroup) {
            const labelEl = parentFormGroup.querySelector('label.form-label, label');
            if (labelEl) {
                const labelText = labelEl.textContent.replace(/[*:]/g, '').trim();
                if (labelText) {
                    return `Search ${singularizeWord(labelText)}...`;
                }
            }
        }

        const firstOpt = select.options[0];
        if (firstOpt && firstOpt.text) {
            const t = firstOpt.text.replace(/^--\s*|\s*--$/g, '').trim();
            if (t.toLowerCase().startsWith('select ')) {
                return `Search ${singularizeWord(t.substring(7))}...`;
            }
            if (t.toLowerCase().startsWith('all ')) {
                return `Search ${singularizeWord(t.substring(4))}...`;
            }
        }

        return 'Type to search...';
    }

    function parseOptionMetadata(option) {
        const text = option.text || '';
        let zone = option.getAttribute('data-zone') || '';
        let code = option.getAttribute('data-code') || '';

        // Extract (Code) e.g., "Gulshan Branch (1594)"
        const codeMatch = text.match(/\(([A-Za-z0-9_-]+)\)/);
        if (codeMatch && !code) {
            code = codeMatch[1];
        }

        // Extract [Zone] e.g., "Gulshan [Dhaka North Zone]"
        const zoneMatch = text.match(/\[(.*?)\]/);
        if (zoneMatch && !zone) {
            zone = zoneMatch[1];
        }

        return { code: code || '', zone: zone || '' };
    }

    function closeAllDropdowns(exceptWrap) {
        document.querySelectorAll('.searchable-select-wrap.open').forEach(w => {
            if (w !== exceptWrap) {
                w.classList.remove('open', 'open-up', 'open-right-aligned');
                const trig = w.querySelector('.searchable-select-trigger');
                if (trig) trig.setAttribute('aria-expanded', 'false');
            }
        });
    }

    /**
     * Upgrades a single native <select> element into an enterprise Search-and-Select dropdown
     */
    function upgradeSelect(select, forceRebuild = false) {
        if (!select || select.tagName !== 'SELECT') return null;
        if (!forceRebuild && (select.getAttribute('data-pos-upgraded') === 'true' || select._posUpgraded)) {
            return select._posWrap || select.closest('.searchable-select-wrap');
        }

        const noSearch = select.hasAttribute('data-no-search') || select.classList.contains('no-search');

        // Check if select is already wrapped
        let wrap = select.parentElement;
        const isAlreadyWrapped = wrap && wrap.classList.contains('searchable-select-wrap');

        if (isAlreadyWrapped) {
            wrap.querySelectorAll('.searchable-select-trigger, .searchable-select-dropdown').forEach(el => el.remove());
        } else {
            wrap = document.createElement('div');
            wrap.className = 'searchable-select-wrap';
            if (select.className) {
                if (select.classList.contains('form-select-sm')) wrap.classList.add('form-select-sm');
                if (select.classList.contains('rounded-pill')) wrap.classList.add('rounded-pill');
                if (select.classList.contains('rounded-3')) wrap.classList.add('rounded-3');
            }
            if (select.style.width) {
                wrap.style.width = select.style.width;
            }
            if (select.style.flex) {
                wrap.style.flex = select.style.flex;
            }
            if (select.hasAttribute('data-no-search')) {
                wrap.setAttribute('data-no-search', 'true');
            }

            select.parentNode.insertBefore(wrap, select.nextSibling);
            wrap.appendChild(select);
        }

        if (select.getAttribute('data-align') === 'right' || select.classList.contains('align-right')) {
            wrap.classList.add('align-right');
            wrap.setAttribute('data-align', 'right');
        }

        select.setAttribute('data-pos-upgraded', 'true');
        select._posUpgraded = true;
        select._posWrap = wrap;
        wrap.setAttribute('data-pos-wrap', 'true');

        if (select.disabled) {
            wrap.classList.add('disabled');
        }

        // Hide native select visually while keeping it form-submittable
        select.style.display = 'none';

        function updateValueState(val) {
            const str = (val === null || val === undefined) ? '' : String(val).trim();
            const hasVal = str !== '' && str.toUpperCase() !== 'ALL';
            wrap.classList.toggle('has-value', Boolean(hasVal));
        }
        updateValueState(select.value);

        const searchPlaceholder = resolveSearchPlaceholder(select, wrap);

        // 1. Create Trigger Button
        const trigger = document.createElement('div');
        trigger.className = 'searchable-select-trigger';
        trigger.setAttribute('tabindex', select.disabled ? '-1' : '0');
        trigger.setAttribute('role', 'combobox');
        trigger.setAttribute('aria-haspopup', 'listbox');
        trigger.setAttribute('aria-expanded', 'false');

        const initialSelectedOption = select.options[select.selectedIndex] || select.options[0];
        const initialLabel = initialSelectedOption ? initialSelectedOption.text : 'Select...';

        trigger.innerHTML = `
            <span class="searchable-select-label text-truncate">${escapeHtml(initialLabel)}</span>
            ${SVG_CHEVRON_DOWN}
        `;
        const labelSpan = trigger.querySelector('.searchable-select-label');

        // 2. Create Floating Dropdown Panel
        const dropdown = document.createElement('div');
        dropdown.className = 'searchable-select-dropdown';
        dropdown.setAttribute('role', 'listbox');

        // 3. Search Bar (Rendered when options > 3 or explicit search allowed)
        let searchInput = null;
        let clearBtn = null;
        if (!noSearch && (select.options.length > 3 || select.hasAttribute('data-search-placeholder'))) {
            const searchBar = document.createElement('div');
            searchBar.className = 'searchable-select-search-bar';
            searchBar.innerHTML = `
                ${SVG_SEARCH}
                <input type="text" class="searchable-select-search-input" placeholder="${escapeHtml(searchPlaceholder)}" autocomplete="off" spellcheck="false" aria-label="${escapeHtml(searchPlaceholder)}">
                <button type="button" class="searchable-select-clear-btn d-none" aria-label="Clear search" title="Clear">
                    ${SVG_CLEAR}
                </button>
            `;
            searchInput = searchBar.querySelector('.searchable-select-search-input');
            clearBtn = searchBar.querySelector('.searchable-select-clear-btn');
            dropdown.appendChild(searchBar);
        }

        // 4. Options List
        const optionsList = document.createElement('div');
        optionsList.className = 'searchable-select-options-list';

        function buildOptions() {
            optionsList.innerHTML = '';
            for (let i = 0; i < select.options.length; i++) {
                const opt = select.options[i];
                const meta = parseOptionMetadata(opt);
                const isSelected = opt.selected;

                const optItem = document.createElement('div');
                optItem.className = 'searchable-select-option' + (isSelected ? ' selected' : '');
                optItem.setAttribute('role', 'option');
                optItem.setAttribute('aria-selected', isSelected ? 'true' : 'false');
                optItem.setAttribute('data-value', opt.value);
                optItem.setAttribute('data-text', (opt.text || '').toLowerCase());
                optItem.setAttribute('data-zone', (opt.getAttribute('data-zone') || meta.zone || '').toLowerCase());
                optItem.setAttribute('data-code', meta.code.toLowerCase());

                let zoneBadge = '';
                const zoneAttr = opt.getAttribute('data-zone') || meta.zone;
                if (zoneAttr && zoneAttr !== 'ALL' && zoneAttr.trim() !== '') {
                    zoneBadge = `<span class="badge bg-light text-muted border ms-2 small flex-shrink-0" style="font-size: 0.68rem; font-weight: normal;">${escapeHtml(zoneAttr)}</span>`;
                }

                optItem.innerHTML = `
                    <div class="d-flex align-items-center text-truncate me-2">
                        <span class="text-truncate">${escapeHtml(opt.text)}</span>
                        ${zoneBadge}
                    </div>
                    <span class="searchable-select-check-wrap ${isSelected ? '' : 'd-none'}">
                        ${SVG_CHECK}
                    </span>
                `;

                optItem.addEventListener('click', function (e) {
                    e.stopPropagation();
                    selectValue(opt.value, opt.text);
                });

                // Mouse hover updates keyboard highlight smoothly
                optItem.addEventListener('mouseenter', function () {
                    setHighlightedOption(optItem);
                });

                optionsList.appendChild(optItem);
            }

            // Empty message
            const emptyMsg = document.createElement('div');
            emptyMsg.className = 'searchable-select-empty d-none';
            emptyMsg.textContent = 'No matching options found';
            optionsList.appendChild(emptyMsg);
        }

        buildOptions();
        dropdown.appendChild(optionsList);

        // Append Trigger and Dropdown to Wrapper
        wrap.appendChild(trigger);
        wrap.appendChild(dropdown);

        // ---------------------------------------------------------------------
        // SELECTION & KEYBOARD NAVIGATION LOGIC
        // ---------------------------------------------------------------------
        function getVisibleOptions() {
            return Array.from(optionsList.querySelectorAll('.searchable-select-option:not(.d-none)'));
        }

        function setHighlightedOption(targetEl) {
            optionsList.querySelectorAll('.searchable-select-option.highlighted').forEach(el => {
                if (el !== targetEl) el.classList.remove('highlighted');
            });
            if (targetEl) {
                targetEl.classList.add('highlighted');
                targetEl.scrollIntoView({ block: 'nearest' });
            }
        }

        function highlightRelative(delta) {
            const visible = getVisibleOptions();
            if (visible.length === 0) return;

            let currIdx = visible.findIndex(el => el.classList.contains('highlighted'));
            if (currIdx === -1) {
                // If nothing highlighted yet, pick selected if visible, else 0
                currIdx = visible.findIndex(el => el.classList.contains('selected'));
                if (currIdx === -1) currIdx = 0;
            } else {
                currIdx += delta;
                if (currIdx < 0) currIdx = visible.length - 1; // Wrap around
                if (currIdx >= visible.length) currIdx = 0;    // Wrap around
            }

            setHighlightedOption(visible[currIdx]);
        }

        function selectHighlightedOption() {
            const visible = getVisibleOptions();
            if (visible.length === 0) return;

            let target = visible.find(el => el.classList.contains('highlighted'));
            if (!target) target = visible.find(el => el.classList.contains('selected')) || visible[0];

            if (target) {
                const val = target.getAttribute('data-value');
                const optEl = Array.from(select.options).find(o => o.value === val);
                const text = optEl ? optEl.text : target.textContent.trim();
                selectValue(val, text);
            }
        }

        function selectValue(val, text) {
            select.value = val;
            updateValueState(val);
            if (labelSpan) labelSpan.textContent = text;

            optionsList.querySelectorAll('.searchable-select-option').forEach(item => {
                const isSelected = item.getAttribute('data-value') === String(val);
                item.classList.toggle('selected', isSelected);
                item.setAttribute('aria-selected', isSelected ? 'true' : 'false');
                const check = item.querySelector('.searchable-select-check-wrap');
                if (check) check.classList.toggle('d-none', !isSelected);
            });

            closeDropdown();
            trigger.focus();

            // Dispatch native change event
            const ev = new Event('change', { bubbles: true });
            select.dispatchEvent(ev);
        }

        function filterOptions(query) {
            const q = (query || '').trim().toLowerCase();
            let visibleCount = 0;
            const items = optionsList.querySelectorAll('.searchable-select-option');
            items.forEach(item => {
                const text = item.getAttribute('data-text') || '';
                const code = item.getAttribute('data-code') || '';
                const zone = item.getAttribute('data-zone') || '';
                const val = (item.getAttribute('data-value') || '').toLowerCase();

                const match = !q || text.includes(q) || code.includes(q) || zone.includes(q) || val.includes(q);
                item.classList.toggle('d-none', !match);
                if (match) visibleCount++;
            });

            const emptyMsg = optionsList.querySelector('.searchable-select-empty');
            if (emptyMsg) emptyMsg.classList.toggle('d-none', visibleCount > 0);

            // Highlight first matching option
            const visible = getVisibleOptions();
            if (visible.length > 0) {
                const selectedVisible = visible.find(el => el.classList.contains('selected'));
                setHighlightedOption(selectedVisible || visible[0]);
            } else {
                setHighlightedOption(null);
            }
        }

        function openDropdown() {
            const isDis = Boolean(select.disabled);
            wrap.classList.toggle('disabled', isDis);
            trigger.setAttribute('tabindex', isDis ? '-1' : '0');
            if (isDis) return;

            closeAllDropdowns(wrap);

            // Intelligent vertical boundary detection (open-up when near screen bottom)
            const rect = trigger.getBoundingClientRect();
            const viewportH = window.innerHeight || document.documentElement.clientHeight;
            const spaceBelow = viewportH - rect.bottom;
            const spaceAbove = rect.top;
            const estimatedMenuH = 280;

            if (spaceBelow < estimatedMenuH && spaceAbove > spaceBelow) {
                wrap.classList.add('open-up');
            } else {
                wrap.classList.remove('open-up');
            }

            // Horizontal alignment boundary
            const viewportW = window.innerWidth || document.documentElement.clientWidth;
            if (viewportW - rect.left < 240) {
                wrap.classList.add('open-right-aligned');
            } else {
                wrap.classList.remove('open-right-aligned');
            }

            wrap.classList.add('open');
            trigger.setAttribute('aria-expanded', 'true');

            // Reset search input and filter
            if (searchInput) {
                searchInput.value = '';
                filterOptions('');
                if (clearBtn) clearBtn.classList.add('d-none');
                setTimeout(() => {
                    searchInput.focus();
                }, 40);
            }

            // Highlight currently selected option and scroll into view
            const selectedOpt = optionsList.querySelector('.searchable-select-option.selected');
            if (selectedOpt) {
                setHighlightedOption(selectedOpt);
            } else {
                const visible = getVisibleOptions();
                if (visible.length > 0) setHighlightedOption(visible[0]);
            }
        }

        function closeDropdown() {
            wrap.classList.remove('open', 'open-up', 'open-right-aligned');
            trigger.setAttribute('aria-expanded', 'false');
        }

        // ---------------------------------------------------------------------
        // EVENT HANDLERS
        // ---------------------------------------------------------------------
        // Click trigger to toggle
        trigger.addEventListener('click', function (e) {
            e.stopPropagation();
            if (wrap.classList.contains('open')) {
                closeDropdown();
            } else {
                openDropdown();
            }
        });

        // Trigger keyboard events: Enter, Space, ArrowDown open dropdown
        trigger.addEventListener('keydown', function (e) {
            if (e.key === 'ArrowDown' || e.key === 'Enter' || e.key === ' ' || e.key === 'Spacebar') {
                e.preventDefault();
                if (!wrap.classList.contains('open')) {
                    openDropdown();
                }
            } else if (e.key === 'Escape') {
                closeDropdown();
            }
        });

        // Search Input events
        if (searchInput) {
            searchInput.addEventListener('input', function () {
                const val = searchInput.value;
                if (clearBtn) clearBtn.classList.toggle('d-none', val.length === 0);
                filterOptions(val);
            });

            // KEYBOARD NAVIGATION: ArrowDown, ArrowUp, Enter, Escape, Tab
            searchInput.addEventListener('keydown', function (e) {
                if (e.key === 'ArrowDown') {
                    e.preventDefault();
                    highlightRelative(1);
                } else if (e.key === 'ArrowUp') {
                    e.preventDefault();
                    highlightRelative(-1);
                } else if (e.key === 'Enter') {
                    e.preventDefault();
                    selectHighlightedOption();
                } else if (e.key === 'Escape') {
                    e.preventDefault();
                    closeDropdown();
                    trigger.focus();
                } else if (e.key === 'Tab') {
                    closeDropdown();
                }
            });

            if (clearBtn) {
                clearBtn.addEventListener('click', function (e) {
                    e.stopPropagation();
                    searchInput.value = '';
                    clearBtn.classList.add('d-none');
                    filterOptions('');
                    searchInput.focus();
                });
            }
        }

        // Keydown directly on dropdown options container when searchInput is not present
        if (!searchInput) {
            trigger.addEventListener('keydown', function (e) {
                if (wrap.classList.contains('open')) {
                    if (e.key === 'ArrowDown') {
                        e.preventDefault();
                        highlightRelative(1);
                    } else if (e.key === 'ArrowUp') {
                        e.preventDefault();
                        highlightRelative(-1);
                    } else if (e.key === 'Enter') {
                        e.preventDefault();
                        selectHighlightedOption();
                    }
                }
            });
        }

        // ---------------------------------------------------------------------
        // TWO-WAY SYNCHRONIZATION WITH NATIVE <select>
        // ---------------------------------------------------------------------
        // Programmatic select.value sync
        select._posSyncValue = function (newVal) {
            updateValueState(newVal);
            const opt = Array.from(select.options).find(o => o.value === String(newVal));
            if (opt && labelSpan) {
                labelSpan.textContent = opt.text;
                optionsList.querySelectorAll('.searchable-select-option').forEach(item => {
                    const isSelected = item.getAttribute('data-value') === String(newVal);
                    item.classList.toggle('selected', isSelected);
                    item.setAttribute('aria-selected', isSelected ? 'true' : 'false');
                    const check = item.querySelector('.searchable-select-check-wrap');
                    if (check) check.classList.toggle('d-none', !isSelected);
                });
            }
        };

        const protoDesc = Object.getOwnPropertyDescriptor(HTMLSelectElement.prototype, 'value');
        if (protoDesc && protoDesc.set && !select._posHooked) {
            select._posHooked = true;
            Object.defineProperty(select, 'value', {
                get: function () {
                    return protoDesc.get.call(this);
                },
                set: function (newVal) {
                    protoDesc.set.call(this, newVal);
                    if (typeof select._posSyncValue === 'function') {
                        select._posSyncValue(newVal);
                    }
                }
            });
        }

        // Native change event listener (when updated by other scripts)
        select.addEventListener('change', function () {
            if (typeof select._posSyncValue === 'function') {
                select._posSyncValue(select.value);
            }
        });

        // Form reset listener
        if (select.form) {
            select.form.addEventListener('reset', function () {
                setTimeout(() => {
                    if (typeof select._posSyncValue === 'function') {
                        select._posSyncValue(select.value);
                    }
                }, 10);
            });
        }

        // Observe dynamic changes to <option> children (e.g. AJAX loaded branches)
        const observer = new MutationObserver(function () {
            buildOptions();
            const currOpt = select.options[select.selectedIndex];
            if (currOpt && labelSpan) {
                labelSpan.textContent = currOpt.text;
                updateValueState(currOpt.value);
            }
        });
        observer.observe(select, { childList: true, subtree: true });

        return wrap;
    }

    function disableBootstrapDropdownConflict(root) {
        const scope = root || document;
        if (!scope.querySelectorAll) return;
        scope.querySelectorAll('.table-action-btn[data-bs-toggle="dropdown"]').forEach(btn => {
            btn.removeAttribute('data-bs-toggle');
            btn.removeAttribute('data-bs-display');
            if (window.bootstrap && window.bootstrap.Dropdown) {
                const inst = window.bootstrap.Dropdown.getInstance(btn);
                if (inst && typeof inst.dispose === 'function') {
                    inst.dispose();
                }
            }
        });
    }

    /**
     * Scans and upgrades all eligible <select> elements in the container
     */
    function initAll(container) {
        const root = container || document;
        disableBootstrapDropdownConflict(root);
        const selects = root.querySelectorAll('select:not([data-pos-upgraded])');
        selects.forEach(sel => {
            upgradeSelect(sel);
        });
    }

    // Global document click closes dropdowns
    document.addEventListener('click', function (e) {
        if (!e.target.closest('.searchable-select-wrap')) {
            closeAllDropdowns();
        }
    });

    // Public API for programmatic integration
    window.PosDropdowns = {
        init: initAll,
        upgrade: upgradeSelect,
        rebuild: function (select) {
            if (!select) return;
            upgradeSelect(select, true);
        },
        closeAll: closeAllDropdowns,
        sync: function (select) {
            if (!select || select.tagName !== 'SELECT') return;
            if (typeof select._posSyncValue === 'function') {
                select._posSyncValue(select.value);
            }
        }
    };

    // Auto-run on DOM ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () {
            initAll();
        });
    } else {
        initAll();
    }

    // Watch for dynamically inserted modals and content
    const bodyObserver = new MutationObserver(function (mutations) {
        let hasNewSelects = false;
        let hasNewActionBtns = false;
        mutations.forEach(mut => {
            mut.addedNodes.forEach(node => {
                if (node.nodeType === 1) {
                    if (node.tagName === 'SELECT' && !node.hasAttribute('data-pos-upgraded')) {
                        hasNewSelects = true;
                    } else if (node.querySelectorAll && node.querySelectorAll('select:not([data-pos-upgraded])').length > 0) {
                        hasNewSelects = true;
                    }
                    if ((node.matches && node.matches('.table-action-btn[data-bs-toggle="dropdown"]')) ||
                        (node.querySelectorAll && node.querySelectorAll('.table-action-btn[data-bs-toggle="dropdown"]').length > 0)) {
                        hasNewActionBtns = true;
                    }
                }
            });
        });
        if (hasNewSelects) {
            initAll();
        } else if (hasNewActionBtns) {
            disableBootstrapDropdownConflict(document);
        }
    });

    if (document.body) {
        bodyObserver.observe(document.body, { childList: true, subtree: true });
    } else {
        document.addEventListener('DOMContentLoaded', function () {
            bodyObserver.observe(document.body, { childList: true, subtree: true });
        });
    }

    // Universal Table Action Menu (3-dot button) Handler
    function closeAllActionMenus() {
        document.querySelectorAll('.table-action-menu.show').forEach(m => {
            m.classList.remove('show');
            m.style.position = '';
            m.style.top = '';
            m.style.left = '';
            m.style.right = '';
            m.style.bottom = '';
            m.style.marginTop = '';
            m.style.visibility = '';
            const b = m.closest('.dropdown')?.querySelector('.table-action-btn');
            if (b) b.setAttribute('aria-expanded', 'false');
        });
    }

    function positionActionMenu(btn, menu) {
        // Measure CSS pixel scale accurately (handles body { zoom: 0.9 } in all Chromium versions)
        menu.style.setProperty('position', 'fixed', 'important');
        menu.style.setProperty('right', 'auto', 'important');
        menu.style.setProperty('bottom', 'auto', 'important');
        menu.style.setProperty('margin-top', '0px', 'important');
        menu.style.setProperty('transform', 'none', 'important');
        menu.style.setProperty('visibility', 'hidden', 'important');
        menu.style.setProperty('top', '0px', 'important');
        menu.style.setProperty('left', '0px', 'important');
        menu.classList.add('show');

        const rect0 = menu.getBoundingClientRect();
        menu.style.setProperty('top', '100px', 'important');
        const rect100 = menu.getBoundingClientRect();
        const scale = (rect100.top - rect0.top) / 100 || 1;

        const btnRect = btn.getBoundingClientRect();
        const menuW = rect0.width || 210;
        const menuH = rect0.height || 160;
        const vw = window.innerWidth || document.documentElement.clientWidth;
        const vh = window.innerHeight || document.documentElement.clientHeight;
        const pad = 8;

        let targetTop = btnRect.bottom + 4;
        if (vh - btnRect.bottom < menuH + pad && btnRect.top > vh - btnRect.bottom) {
            targetTop = Math.max(pad, btnRect.top - menuH - 4);
        }

        let targetLeft = btnRect.right - menuW;
        if (targetLeft < pad) targetLeft = pad;
        if (targetLeft + menuW > vw - pad) targetLeft = Math.max(pad, vw - menuW - pad);

        menu.style.setProperty('top', ((targetTop - rect0.top) / scale) + 'px', 'important');
        menu.style.setProperty('left', ((targetLeft - rect0.left) / scale) + 'px', 'important');
        menu.style.setProperty('visibility', 'visible', 'important');
    }

    document.addEventListener('click', function (e) {
        const actionBtn = e.target.closest('.table-action-btn');
        if (actionBtn) {
            e.preventDefault();
            e.stopPropagation();
            if (actionBtn.hasAttribute('data-bs-toggle')) {
                actionBtn.removeAttribute('data-bs-toggle');
                actionBtn.removeAttribute('data-bs-display');
            }
            const parentDropdown = actionBtn.closest('.dropdown');
            const menu = parentDropdown ? parentDropdown.querySelector('.dropdown-menu') : null;
            if (!menu) return;

            const isShown = menu.classList.contains('show');
            closeAllActionMenus();

            if (!isShown) {
                positionActionMenu(actionBtn, menu);
                actionBtn.setAttribute('aria-expanded', 'true');
            }
            return;
        }

        // Close open action menus on outside click
        if (!e.target.closest('.table-action-menu')) {
            closeAllActionMenus();
        }
    });

    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
            closeAllActionMenus();
        }
    });

    window.addEventListener('resize', closeAllActionMenus);
    document.addEventListener('scroll', function (e) {
        if (e.target && e.target.closest && e.target.closest('.table-action-menu')) return;
        closeAllActionMenus();
    }, true);

})(window, document);
