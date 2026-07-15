/**
 * Toast Notifications Manager
 */

const toastContainer = document.getElementById('toastContainer');

export const toast = {
    /**
     * Show success toast
     * @param {string} message 
     */
    success(message) {
        this.show(message, 'success');
    },

    /**
     * Show error toast
     * @param {string} message 
     */
    error(message) {
        this.show(message, 'error');
    },

    /**
     * Render toast item
     */
    show(message, type = 'success') {
        if (!toastContainer) return;

        const toastElement = document.createElement('div');
        toastElement.className = `toast ${type}`;
        
        // Add icons based on type
        const iconSpan = document.createElement('span');
        iconSpan.innerHTML = type === 'success' ? '✓' : '⚠️';
        
        const messageSpan = document.createElement('span');
        messageSpan.textContent = message;

        toastElement.appendChild(iconSpan);
        toastElement.appendChild(messageSpan);
        toastContainer.appendChild(toastElement);

        // Fade out and remove after 3.5 seconds
        setTimeout(() => {
            toastElement.classList.add('fade-out');
            // Remove from DOM when animation finishes
            toastElement.addEventListener('animationend', () => {
                toastElement.remove();
            });
        }, 3500);
    }
};
