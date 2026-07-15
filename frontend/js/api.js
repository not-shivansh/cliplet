/**
 * API Wrapper for Cliplet REST communication
 */

const API_BASE_URL = '/api/v1';

/**
 * Handle API responses and catch HTTP status errors
 */
async function handleResponse(response) {
    let result;
    try {
        result = await response.json();
    } catch (e) {
        throw new Error('Server Error');
    }

    if (!response.ok) {
        throw new Error(result.message || 'Server Error');
    }
    return result;
}

export const api = {
    /**
     * Create a new clipboard entry
     * @param {string} content 
     * @param {string} expiration 
     * @param {boolean} burnAfterRead 
     */
    async createClipboard(content, expiration, burnAfterRead) {
        try {
            const response = await fetch(`${API_BASE_URL}/clipboards`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ content, expiration, burnAfterRead })
            });
            return await handleResponse(response);
        } catch (error) {
            console.error('API createClipboard error:', error);
            throw error;
        }
    },

    /**
     * Retrieve clipboard entry using 6-digit code
     * @param {string} code 
     */
    async retrieveClipboard(code) {
        try {
            const response = await fetch(`${API_BASE_URL}/clipboards/retrieve`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ code })
            });
            return await handleResponse(response);
        } catch (error) {
            console.error('API retrieveClipboard error:', error);
            throw error;
        }
    }
};
