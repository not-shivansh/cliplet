import { initSend } from './send.js';
import { initRetrieve } from './retrieve.js';

document.addEventListener('DOMContentLoaded', () => {
    // Initialise Send Panel functionality
    initSend();

    // Initialise Retrieve Panel functionality
    initRetrieve();

    console.log('Cliplet Single-Page Application initialized successfully.');
});
