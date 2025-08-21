// Chat Widget JavaScript
document.addEventListener('DOMContentLoaded', function() {
    const chatWidget = document.querySelector('.chat-widget');
    const chatContainer = document.getElementById('chatContainer');
    const chatButton = document.getElementById('chatButton');
    const chatClose = document.getElementById('chatClose');
    const chatMessages = document.getElementById('chatMessages');
    const chatForm = document.getElementById('chatForm');
    const messageInput = document.getElementById('messageInput');
    const sendButton = document.getElementById('sendButton');
    const typingIndicator = document.getElementById('typingIndicator');
    const chatIndicator = document.getElementById('chatIndicator');
    
    let chatOpen = false;
    
    // Show chat indicator after page loads
    setTimeout(() => {
        if (chatIndicator && !chatOpen) {
            chatIndicator.style.opacity = '1';
            // Also highlight the chat button
            if (chatButton) {
                chatButton.classList.add('highlight');
            }
        }
    }, 2000);
    
    // Hide indicator after 10 seconds if chat not opened
    setTimeout(() => {
        if (chatIndicator && !chatOpen) {
            chatIndicator.classList.add('hidden');
            // Remove highlight from chat button
            if (chatButton) {
                chatButton.classList.remove('highlight');
            }
        }
    }, 12000);

    // Toggle chat
    function toggleChat() {
        chatOpen = !chatOpen;
        chatContainer.classList.toggle('open', chatOpen);
        
        if (chatOpen) {
            messageInput.focus();
            // Hide the chat indicator when chat is opened
            if (chatIndicator) {
                chatIndicator.classList.add('hidden');
            }
            // Remove highlight from chat button
            if (chatButton) {
                chatButton.classList.remove('highlight');
            }
        }
    }

    chatButton.addEventListener('click', toggleChat);
    chatClose.addEventListener('click', toggleChat);

    // Auto-resize textarea
    messageInput.addEventListener('input', function() {
        this.style.height = 'auto';
        this.style.height = Math.min(this.scrollHeight, 100) + 'px';
    });

    // Handle form submission
    chatForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const message = messageInput.value.trim();
        if (!message) return;
        
        // Add user message to chat
        addMessage(message, 'user');
        
        // Clear input and reset height
        messageInput.value = '';
        messageInput.style.height = 'auto';
        sendButton.disabled = true;
        
        // Show typing indicator
        typingIndicator.classList.add('active');
        
        try {
            // Send message to server
            const response = await fetch('/chat/send', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: 'message=' + encodeURIComponent(message)
            });
            
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            
            const reply = await response.text();
            
            // Hide typing indicator
            typingIndicator.classList.remove('active');
            
            // Add bot response to chat
            addMessage(reply, 'bot');
            
        } catch (error) {
            console.error('Error:', error);
            typingIndicator.classList.remove('active');
            addMessage('Sorry, there was an error processing your message. Please try again.', 'bot');
        } finally {
            sendButton.disabled = false;
            messageInput.focus();
        }
    });

    function addMessage(content, sender) {
        // Remove welcome message if it exists
        const welcomeMsg = chatMessages.querySelector('.welcome-message');
        if (welcomeMsg) {
            welcomeMsg.remove();
        }
        
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${sender}`;
        
        if (sender === 'bot') {
            const avatar = document.createElement('div');
            avatar.className = 'bot-avatar';
            avatar.textContent = 'AI';
            messageDiv.appendChild(avatar);
        }
        
        const messageContent = document.createElement('div');
        messageContent.className = 'message-content';
        messageContent.textContent = content;
        
        messageDiv.appendChild(messageContent);
        chatMessages.appendChild(messageDiv);
        
        // Scroll to bottom
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    // Global function for quick action buttons
    window.sendQuickMessage = function(message) {
        messageInput.value = message;
        chatForm.dispatchEvent(new Event('submit'));
    };

    // Handle Enter key in textarea (submit) and Shift+Enter (new line)
    messageInput.addEventListener('keydown', function(e) {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            chatForm.dispatchEvent(new Event('submit'));
        }
    });
});