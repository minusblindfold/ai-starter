// RAG Page JavaScript
document.addEventListener('DOMContentLoaded', function() {
    const uploadArea = document.getElementById('uploadArea');
    const fileInput = document.getElementById('fileInput');
    const browseButton = document.getElementById('browseButton');
    const progressSection = document.getElementById('progressSection');
    const progressList = document.getElementById('progressList');
    const clearButton = document.getElementById('clearButton');

    // Upload area drag and drop
    uploadArea.addEventListener('click', () => fileInput.click());
    browseButton.addEventListener('click', (e) => {
        e.stopPropagation();
        fileInput.click();
    });

    // Drag and drop events
    uploadArea.addEventListener('dragover', (e) => {
        e.preventDefault();
        uploadArea.classList.add('dragover');
    });

    uploadArea.addEventListener('dragleave', (e) => {
        e.preventDefault();
        uploadArea.classList.remove('dragover');
    });

    uploadArea.addEventListener('drop', (e) => {
        e.preventDefault();
        uploadArea.classList.remove('dragover');
        const files = Array.from(e.dataTransfer.files);
        handleFiles(files);
    });

    // File input change
    fileInput.addEventListener('change', (e) => {
        const files = Array.from(e.target.files);
        handleFiles(files);
    });

    // Clear button event listener
    clearButton.addEventListener('click', clearKnowledgeBase);


    function handleFiles(files) {
        if (files.length === 0) return;

        // Filter for .txt files only
        const txtFiles = files.filter(file => file.name.toLowerCase().endsWith('.txt'));
        
        if (txtFiles.length !== files.length) {
            showNotification('Only .txt files are supported', 'error');
        }

        if (txtFiles.length === 0) return;

        // Show progress section
        progressSection.style.display = 'block';
        progressList.innerHTML = '';

        // Process each file
        txtFiles.forEach(file => processFile(file));

        // Clear file input
        fileInput.value = '';
    }

    async function processFile(file) {
        const progressItem = createProgressItem(file.name);
        progressList.appendChild(progressItem);

        try {
            // Validate file size (10MB limit)
            const maxSize = 10 * 1024 * 1024;
            if (file.size > maxSize) {
                updateProgressItem(progressItem, 'error', 'File size exceeds 10MB limit');
                return;
            }

            updateProgressItem(progressItem, 'processing', 'Uploading...', 25);

            // Create FormData
            const formData = new FormData();
            formData.append('file', file);

            updateProgressItem(progressItem, 'processing', 'Processing...', 50);

            // Upload file
            const response = await fetch('/api/rag/upload', {
                method: 'POST',
                body: formData
            });

            const result = await response.json();

            if (response.ok && result.success) {
                updateProgressItem(progressItem, 'completed', 
                    `Processed ${result.chunksProcessed} chunks`, 100);
                
                
                showNotification(`Successfully processed ${file.name}`, 'success');
            } else {
                updateProgressItem(progressItem, 'error', result.message || 'Upload failed');
                showNotification(`Failed to process ${file.name}: ${result.message}`, 'error');
            }

        } catch (error) {
            console.error('Error uploading file:', error);
            updateProgressItem(progressItem, 'error', 'Upload failed: ' + error.message);
            showNotification(`Error processing ${file.name}`, 'error');
        }
    }

    function createProgressItem(filename) {
        const item = document.createElement('div');
        item.className = 'progress-item';
        item.innerHTML = `
            <div class="progress-filename">${escapeHtml(filename)}</div>
            <div class="progress-status processing">Processing...</div>
            <div class="progress-bar">
                <div class="progress-fill" style="width: 0%"></div>
            </div>
        `;
        return item;
    }

    function updateProgressItem(item, status, message, progress = 0) {
        const statusElement = item.querySelector('.progress-status');
        const progressFill = item.querySelector('.progress-fill');
        
        statusElement.className = `progress-status ${status}`;
        statusElement.textContent = message;
        
        if (progressFill) {
            progressFill.style.width = `${progress}%`;
        }
    }

    async function clearKnowledgeBase() {
        if (!confirm('Are you sure you want to clear the entire knowledge base? This action cannot be undone.')) {
            return;
        }

        try {
            clearButton.disabled = true;
            clearButton.textContent = 'Clearing...';

            const response = await fetch('/api/rag/clear', {
                method: 'DELETE'
            });

            const result = await response.json();

            if (response.ok && result.success) {
                showNotification('Knowledge base cleared successfully', 'success');
            } else {
                showNotification(`Failed to clear knowledge base: ${result.message || 'Unknown error'}`, 'error');
            }

        } catch (error) {
            console.error('Error clearing knowledge base:', error);
            showNotification('Error clearing knowledge base', 'error');
        } finally {
            clearButton.disabled = false;
            clearButton.textContent = 'Clear Knowledge Base';
        }
    }

    function showNotification(message, type) {
        // Create notification element
        const notification = document.createElement('div');
        notification.className = `notification ${type}`;
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: ${type === 'success' ? '#10b981' : '#ef4444'};
            color: white;
            padding: 12px 20px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
            z-index: 1000;
            animation: slideIn 0.3s ease;
        `;
        notification.textContent = message;

        // Add to page
        document.body.appendChild(notification);

        // Remove after 5 seconds
        setTimeout(() => {
            notification.style.animation = 'slideOut 0.3s ease';
            setTimeout(() => {
                if (notification.parentNode) {
                    notification.parentNode.removeChild(notification);
                }
            }, 300);
        }, 5000);
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    // Add CSS for notifications
    const style = document.createElement('style');
    style.textContent = `
        @keyframes slideIn {
            from {
                transform: translateX(100%);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
            }
        }
        
        @keyframes slideOut {
            from {
                transform: translateX(0);
                opacity: 1;
            }
            to {
                transform: translateX(100%);
                opacity: 0;
            }
        }
    `;
    document.head.appendChild(style);
});