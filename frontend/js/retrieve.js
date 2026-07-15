import { api } from './api.js';
import { toast } from './toast.js';

export function initRetrieve() {
    const digitInputs = Array.from(document.querySelectorAll('#digitInputContainer .digit-input'));
    const btnRetrieve = document.getElementById('btnRetrieve');
    const retrievedContentContainer = document.getElementById('retrievedContentContainer');
    const retrievedTextArea = document.getElementById('retrievedTextArea');
    const btnCopyContent = document.getElementById('btnCopyContent');
    const btnClearContent = document.getElementById('btnClearContent');
    const burnWarningText = document.getElementById('burnWarningText');

    if (digitInputs.length === 0 || !btnRetrieve || !retrievedContentContainer) return;

    // Handle inputs for 6-digit fields
    digitInputs.forEach((input, index) => {
        // Prevent typing non-digits
        input.addEventListener('keydown', (e) => {
            if (e.key === 'Backspace') {
                if (input.value === '') {
                    // Focus previous input if current is empty
                    if (index > 0) {
                        digitInputs[index - 1].focus();
                        digitInputs[index - 1].value = '';
                    }
                } else {
                    input.value = '';
                }
                updateRetrieveButtonState();
                e.preventDefault();
                return;
            }

            // Arrow keys navigation
            if (e.key === 'ArrowLeft' && index > 0) {
                digitInputs[index - 1].focus();
                e.preventDefault();
                return;
            }
            if (e.key === 'ArrowRight' && index < digitInputs.length - 1) {
                digitInputs[index + 1].focus();
                e.preventDefault();
                return;
            }

            // Ignore non-numeric keys, but allow utility keys (Tab, Enter)
            if (!/^[0-9]$/.test(e.key) && e.key !== 'Tab' && e.key !== 'Enter') {
                e.preventDefault();
            }
        });

        // Handle auto-focus jump
        input.addEventListener('input', (e) => {
            const val = input.value;
            // Clean non-digits just in case
            input.value = val.replace(/[^0-9]/g, '');

            if (input.value !== '') {
                if (index < digitInputs.length - 1) {
                    digitInputs[index + 1].focus();
                }
            }
            updateRetrieveButtonState();
        });

        // Paste support: distributes pasted 6-digit text across inputs
        input.addEventListener('paste', (e) => {
            e.preventDefault();
            const pastedData = (e.clipboardData || window.clipboardData).getData('text');
            const cleanDigits = pastedData.replace(/[^0-9]/g, '').substring(0, 6);

            if (cleanDigits.length > 0) {
                for (let i = 0; i < cleanDigits.length; i++) {
                    if (digitInputs[i]) {
                        digitInputs[i].value = cleanDigits[i];
                    }
                }
                // Focus the next empty input, or the last input if full
                const nextFocusIndex = Math.min(cleanDigits.length, digitInputs.length - 1);
                digitInputs[nextFocusIndex].focus();
                updateRetrieveButtonState();
            }
        });
    });

    // Update Retrieve button active status
    function updateRetrieveButtonState() {
        const code = getCodeString();
        btnRetrieve.disabled = code.length !== 6;
    }

    // Combine inputs to single code string
    function getCodeString() {
        return digitInputs.map(input => input.value).join('');
    }

    // Handle Retrieve action
    btnRetrieve.addEventListener('click', async () => {
        const code = getCodeString();
        if (code.length !== 6) {
            toast.error('Invalid Code');
            return;
        }

        btnRetrieve.disabled = true;
        btnRetrieve.textContent = 'Retrieving...';

        try {
            const response = await api.retrieveClipboard(code);
            if (response.success && response.data) {
                const { content } = response.data;
                retrievedTextArea.value = content;
                retrievedContentContainer.classList.remove('hidden');

                // Determine if it was a burn-after-read retrieve
                // In the API, the backend immediately deletes it or sets deleted = true.
                // We'll show the warning note if we got a successful retrieval for burn-after-read clipboard
                // We can know if it's burn after read by adding custom headers or if we assume all retrievals delete it.
                // Wait! Since default is burn after read and the PRD says "If burn-after-read -> Delete record",
                // we can let the UI know that the clipboard is deleted on retrieve.
                // Wait! Let's display the burn warning if the response implies it was deleted, or check if we return that metadata.
                // Let's check: the retrieve response contains data, but does it include "burnAfterRead"?
                // Let's modify our retrieve response data to return if it was burned! Or we can check if it returns.
                // Wait! Let's check: `ClipboardRetrieveResponseData` didn't have `burnAfterRead` field in the PRD request list.
                // BUT wait! We can add `burnAfterRead` or we can just look at the PRD:
                // "If burn-after-read -> Delete record."
                // Wait, if it's burn-after-read, it's deleted immediately. Can we just show the warning if it's successfully retrieved?
                // Wait, we can add `burnAfterRead` field to our retrieve response data, or we can see if it's set.
                // Ah, the PRD JSON retrieve response shows:
                // `{ "success": true, "data": { "content": "Hello World", "createdAt": "...", "expiresAt": "...", "views": 1 } }`
                // Let's add `burnAfterRead` to `ClipboardRetrieveResponseData` so the frontend knows to display the warning!
                // Wait, that is an EXTREMELY smart and clean detail! Let's check if we added it.
                // In my earlier DTO, `ClipboardRetrieveResponseData` did not have `burnAfterRead` field. We can add it!
                // Let's add it to `ClipboardRetrieveResponseData` using `replace_file_content` or `multi_replace_file_content` if we need to.
                // Wait! We can show the warning if `views` matches or if the clipboard was a burn-after-read type.
                // Let's update `ClipboardRetrieveResponseData.java` and `ClipboardController.java` to return `burnAfterRead`.
                
                // Let's write the frontend logic to read it first:
                if (response.data.burnAfterRead) {
                    burnWarningText.classList.remove('hidden');
                } else {
                    burnWarningText.classList.add('hidden');
                }

                // Smooth scroll to container
                retrievedContentContainer.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
            } else {
                toast.error(response.message || 'Server Error');
            }
        } catch (error) {
            // Check specific messages to match PRD Toast requirements: "Invalid Code", "Clipboard Expired", "Server Error"
            const msg = error.message;
            if (msg.includes('not found') || msg.includes('Invalid')) {
                toast.error('Invalid Code');
            } else if (msg.includes('Expired')) {
                toast.error('Clipboard Expired');
            } else {
                toast.error('Server Error');
            }
        } finally {
            btnRetrieve.disabled = false;
            btnRetrieve.textContent = 'Retrieve Clipboard Content';
        }
    });

    // Handle Copy Content
    btnCopyContent.addEventListener('click', async () => {
        const content = retrievedTextArea.value;
        if (!content) return;

        try {
            await navigator.clipboard.writeText(content);
            toast.success('Copied');
            
            btnCopyContent.textContent = 'Copied!';
            btnCopyContent.classList.add('btn-primary');
            setTimeout(() => {
                btnCopyContent.textContent = 'Copy';
                btnCopyContent.classList.remove('btn-primary');
            }, 2000);
        } catch (err) {
            console.error('Failed to copy content: ', err);
            toast.error('Failed to copy');
        }
    });

    // Handle Clear Content
    btnClearContent.addEventListener('click', () => {
        // Clear retrieved view
        retrievedTextArea.value = '';
        retrievedContentContainer.classList.add('hidden');
        burnWarningText.classList.add('hidden');

        // Clear 6 digit inputs
        digitInputs.forEach(input => input.value = '');
        digitInputs[0].focus();

        updateRetrieveButtonState();
        toast.success('Cleared');
    });
}
