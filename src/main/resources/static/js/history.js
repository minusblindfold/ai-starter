// History Page JavaScript
document.addEventListener('DOMContentLoaded', function() {
    let currentPeriod = 7;

    // Load statistics and history on page load
    loadStatistics();
    loadChatHistory();

    // Filter buttons
    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            currentPeriod = parseInt(this.dataset.period);
            loadStatistics();
            loadChatHistory();
        });
    });

    async function loadStatistics() {
        try {
            const endDate = new Date();
            const startDate = new Date();
            startDate.setDate(endDate.getDate() - currentPeriod);

            const response = await fetch(`/api/chat-metrics/stats?start=${startDate.toISOString()}&end=${endDate.toISOString()}`);
            
            if (!response.ok) {
                throw new Error('Failed to load statistics');
            }
            
            const stats = await response.json();
            
            // Update stat cards
            document.getElementById('totalChats').textContent = stats.totalRequests || 0;
            document.getElementById('avgResponseTime').textContent = 
                stats.averageProcessingTimeMs ? `${Math.round(stats.averageProcessingTimeMs)}ms` : '-';
            document.getElementById('successRate').textContent = stats.successRate || '-';
            document.getElementById('totalTokens').textContent = 
                stats.tokenUsage?.totalTokens ? formatNumber(stats.tokenUsage.totalTokens) : '-';
            
        } catch (error) {
            console.error('Error loading statistics:', error);
            // Set default values on error
            document.getElementById('totalChats').textContent = '-';
            document.getElementById('avgResponseTime').textContent = '-';
            document.getElementById('successRate').textContent = '-';
            document.getElementById('totalTokens').textContent = '-';
        }
    }

    async function loadChatHistory() {
        const historyList = document.getElementById('historyList');
        historyList.innerHTML = '<div class="loading">Loading chat history...</div>';

        try {
            const response = await fetch('/api/chat-metrics/recent');
            
            if (!response.ok) {
                throw new Error('Failed to load chat history');
            }
            
            const history = await response.json();
            
            if (history.length === 0) {
                historyList.innerHTML = '<div class="no-history">No chat history found</div>';
                return;
            }
            
            historyList.innerHTML = '';
            
            history.forEach(chat => {
                const chatItem = createChatHistoryItem(chat);
                historyList.appendChild(chatItem);
            });
            
        } catch (error) {
            console.error('Error loading chat history:', error);
            historyList.innerHTML = '<div class="error">Failed to load chat history</div>';
        }
    }

    function createChatHistoryItem(chat) {
        const item = document.createElement('div');
        item.className = 'history-item';
        
        const statusIcon = chat.status === 'COMPLETED' ? '✅' : 
                          chat.status === 'FAILED' ? '❌' : '⏳';
        
        const date = new Date(chat.requestTimestamp);
        const timeAgo = getTimeAgo(date);
        
        item.innerHTML = `
            <div class="history-header">
                <div class="history-status">${statusIcon}</div>
                <div class="history-time">${timeAgo}</div>
                <div class="history-model">${chat.modelUsed || 'Unknown'}</div>
            </div>
            <div class="history-content">
                <div class="user-message">
                    <strong>You:</strong> ${escapeHtml(chat.userMessage)}
                </div>
                ${chat.aiResponse ? `
                    <div class="ai-response">
                        <strong>AI:</strong> ${escapeHtml(chat.aiResponse)}
                    </div>
                ` : ''}
                ${chat.errorMessage ? `
                    <div class="error-message">
                        <strong>Error:</strong> ${escapeHtml(chat.errorMessage)}
                    </div>
                ` : ''}
            </div>
            <div class="history-footer">
                ${chat.processingTimeMs ? `<span class="processing-time">${chat.processingTimeMs}ms</span>` : ''}
                ${chat.tokensUsed ? `<span class="tokens-used">${chat.tokensUsed} tokens</span>` : ''}
            </div>
        `;
        
        return item;
    }

    function formatNumber(num) {
        if (num >= 1000000) {
            return (num / 1000000).toFixed(1) + 'M';
        } else if (num >= 1000) {
            return (num / 1000).toFixed(1) + 'K';
        }
        return num.toString();
    }

    function getTimeAgo(date) {
        const now = new Date();
        const diffInMinutes = Math.floor((now - date) / (1000 * 60));
        
        if (diffInMinutes < 1) return 'Just now';
        if (diffInMinutes < 60) return `${diffInMinutes}m ago`;
        
        const diffInHours = Math.floor(diffInMinutes / 60);
        if (diffInHours < 24) return `${diffInHours}h ago`;
        
        const diffInDays = Math.floor(diffInHours / 24);
        if (diffInDays < 7) return `${diffInDays}d ago`;
        
        return date.toLocaleDateString();
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
});