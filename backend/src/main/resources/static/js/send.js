import { api } from './api.js';
import { toast } from './toast.js';

let countdownInterval = null;

export function initSend() {
    const clipContent = document.getElementById('clipContent');
    const charCounter = document.getElementById('charCounter');
    const expirationSelect = document.getElementById('expirationSelect');
    const burnSwitch = document.getElementById('burnSwitch');
    const btnGenerate = document.getElementById('btnGenerate');

    const codeOutputContainer = document.getElementById('codeOutputContainer');
    const generatedCodeText = document.getElementById('generatedCodeText');
    const codeExpiryText = document.getElementById('codeExpiryText');
    const btnCopyCode = document.getElementById('btnCopyCode');

    if (!clipContent || !charCounter || !btnGenerate) return;

    // Track character counter
    clipContent.addEventListener('input', () => {
        const length = clipContent.value.length;
        charCounter.textContent = `${length.toLocaleString()} / 100,000`;

        if (length > 100000) {
            charCounter.classList.add('error');
        } else {
            charCounter.classList.remove('error');
        }
    });

    // Handle Generate Code
    btnGenerate.addEventListener('click', async () => {
        const content = clipContent.value;
        
        if (!content || content.trim().isEmpty) {
            toast.error('Content required');
            return;
        }

        if (content.length > 100000) {
            toast.error('Content exceeds maximum character limit');
            return;
        }

        const expiration = expirationSelect.value;
        const burnAfterRead = burnSwitch.checked;

        btnGenerate.disabled = true;
        btnGenerate.textContent = 'Generating...';

        try {
            const response = await api.createClipboard(content, expiration, burnAfterRead);
            if (response.success && response.data) {
                const { code, expiresAt } = response.data;

                // Display generated code
                generatedCodeText.textContent = code;
                btnCopyCode.removeAttribute('disabled');

                // Start live countdown timer
                if (countdownInterval) {
                    clearInterval(countdownInterval);
                }

                const expiryDate = new Date(expiresAt);
                
                function updateTimer() {
                    const now = new Date();
                    const diffMs = expiryDate - now;

                    if (diffMs <= 0) {
                        clearInterval(countdownInterval);
                        codeExpiryText.textContent = "Expired";
                        btnCopyCode.setAttribute('disabled', 'true');
                        generatedCodeText.textContent = "######";
                        toast.error('Clipboard Expired');
                        return;
                    }

                    const totalSecs = Math.floor(diffMs / 1000);
                    const mins = Math.floor(totalSecs / 60);
                    const secs = totalSecs % 60;
                    const formattedSecs = secs < 10 ? '0' + secs : secs;

                    codeExpiryText.textContent = `Expires in ${mins}:${formattedSecs}`;
                }

                updateTimer();
                countdownInterval = setInterval(updateTimer, 1000);

                codeOutputContainer.classList.remove('hidden');
                toast.success('Code Generated');

                // Smooth scroll to code output box on mobile
                codeOutputContainer.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
            } else {
                toast.error(response.message || 'Server Error');
            }
        } catch (error) {
            toast.error(error.message || 'Server Error');
        } finally {
            btnGenerate.disabled = false;
            btnGenerate.textContent = 'Generate 6-Digit Code';
        }
    });

    // Handle copy code button
    btnCopyCode.addEventListener('click', async () => {
        const code = generatedCodeText.textContent;
        if (code === '######') return;

        try {
            await navigator.clipboard.writeText(code);
            toast.success('Copied');
            
            // Show temporary checkmark status in button
            const iconCopied = btnCopyCode.querySelector('.icon-copied');
            const btnText = btnCopyCode.querySelector('.btn-icon-text');

            if (iconCopied && btnText) {
                iconCopied.classList.remove('hidden');
                btnText.textContent = 'Copied!';
                btnCopyCode.classList.add('btn-primary');

                setTimeout(() => {
                    iconCopied.classList.add('hidden');
                    btnText.textContent = 'Copy Code';
                    btnCopyCode.classList.remove('btn-primary');
                }, 2000);
            }
        } catch (err) {
            console.error('Failed to copy code: ', err);
            toast.error('Failed to copy');
        }
    });
}

/**
 * Maps expiration codes to readable text labels
 */
function getExpirationTimeText(expiration) {
    switch (expiration) {
        case '10m': return '10 minutes';
        case '30m': return '30 minutes';
        case '1h': return '1 hour';
        case '6h': return '6 hours';
        case '24h': return '24 hours';
        default: return '10 minutes';
    }
}
