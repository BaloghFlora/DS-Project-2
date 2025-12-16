import React, { useState, useEffect, useRef } from 'react';
import SockJS from 'sockjs-client';
import Stomp from 'stompjs';
import { Button, Card, CardBody, CardHeader, Input, CardFooter } from 'reactstrap';
import { useAuth } from '../auth/AuthContext'; // Imports from your existing AuthContext

const ChatWidget = () => {
    const { user } = useAuth(); // Get current logged-in user
    const [isOpen, setIsOpen] = useState(false);
    const [messages, setMessages] = useState([]);
    const [inputText, setInputText] = useState("");
    const [connected, setConnected] = useState(false);
    
    const stompClientRef = useRef(null);
    const messagesEndRef = useRef(null);

    const toggleChat = () => setIsOpen(!isOpen);

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    };

    useEffect(() => {
        scrollToBottom();
    }, [messages, isOpen]);

    // Connect to WebSocket when user is logged in
    useEffect(() => {
        if (user && !connected) {
            connect();
        }
        return () => {
            if (stompClientRef.current) {
                stompClientRef.current.disconnect();
            }
        };
        // eslint-disable-next-line
    }, [user]);

    const connect = () => {
        // Connect to the Chat Service via the Traefik Gateway
        // Ensure your docker-compose exposes Traefik on port 80 or 8000.
        // Based on your previous docker-compose, Traefik was on port 80.
        // If your chat-service label PathPrefix is /chat, use that here.
        const socket = new SockJS('http://localhost:8000/chat'); 
        const stompClient = Stomp.over(socket);
        
        stompClient.debug = null; // Disable debug logs

        stompClient.connect({}, (frame) => {
            setConnected(true);
            stompClientRef.current = stompClient;
            
            // 1. Subscribe to Public/Admin Chat
            stompClient.subscribe('/topic/messages', (message) => {
                showMessage(JSON.parse(message.body));
            });

            // 2. Subscribe to Private/Bot Support
            stompClient.subscribe('/topic/support', (message) => {
                showMessage(JSON.parse(message.body));
            });
            
        }, (error) => {
            console.error("Connection error: " + error);
            setConnected(false);
        });
    };

    const showMessage = (msg) => {
        setMessages((prev) => [...prev, msg]);
    };

    const sendMessage = () => {
        if (stompClientRef.current && inputText.trim()) {
            const chatMessage = {
                sender: user.name || user.username || "User", // Adjust based on your User object structure
                content: inputText,
                timestamp: new Date().toISOString()
            };
            
            // Send to standard chat (Admin)
            stompClientRef.current.send("/app/sendMessage", {}, JSON.stringify(chatMessage));
            setInputText("");
        }
    };

    const askBot = () => {
        if (stompClientRef.current && inputText.trim()) {
             const chatMessage = {
                sender: user.name || user.username || "User",
                content: inputText,
                timestamp: new Date().toISOString()
            };
            
            // Optimistically add user message to UI
            showMessage(chatMessage);

            // Send to Support Bot (Rules/AI)
            stompClientRef.current.send("/app/support", {}, JSON.stringify(chatMessage));
            setInputText("");
        }
    };

    if (!user) return null; // Hide chat if not logged in

    return (
        <div style={{ position: 'fixed', bottom: '20px', right: '20px', zIndex: 1000 }}>
            {/* Minimized Chat Button */}
            {!isOpen && (
                <Button color="primary" onClick={toggleChat} style={{ borderRadius: '50%', width: '60px', height: '60px', fontSize: '24px', boxShadow: '0 4px 8px rgba(0,0,0,0.2)' }}>
                    💬
                </Button>
            )}

            {/* Maximized Chat Window */}
            {isOpen && (
                <Card style={{ width: '350px', height: '500px', display: 'flex', flexDirection: 'column', boxShadow: '0 4px 12px rgba(0,0,0,0.3)' }}>
                    <CardHeader onClick={toggleChat} style={{ cursor: 'pointer', background: '#007bff', color: 'white', display: 'flex', justifyContent: 'space-between' }}>
                        <span>Energy Support</span>
                        <span>▼</span>
                    </CardHeader>
                    
                    <CardBody style={{ flex: 1, overflowY: 'auto', background: '#f8f9fa', padding: '10px' }}>
                        {messages.map((msg, index) => (
                            <div key={index} style={{ 
                                display: 'flex', 
                                justifyContent: msg.sender === (user.name || user.username || "User") ? 'flex-end' : 'flex-start',
                                marginBottom: '10px' 
                            }}>
                                <div style={{ 
                                    maxWidth: '80%', 
                                    padding: '8px 12px', 
                                    borderRadius: '15px', 
                                    background: msg.sender === (user.name || user.username || "User") ? '#007bff' : (msg.sender === 'System' ? '#28a745' : '#e9ecef'),
                                    color: msg.sender === (user.name || user.username || "User") || msg.sender === 'System' ? 'white' : 'black',
                                    fontSize: '0.9rem'
                                }}>
                                    {msg.sender !== (user.name || user.username || "User") && <div style={{fontSize: '0.7rem', fontWeight: 'bold', marginBottom: '2px'}}>{msg.sender}</div>}
                                    {msg.content}
                                </div>
                            </div>
                        ))}
                        <div ref={messagesEndRef} />
                    </CardBody>

                    <CardFooter style={{ padding: '10px' }}>
                        <Input 
                            type="text" 
                            placeholder="Type a message..." 
                            value={inputText}
                            onChange={(e) => setInputText(e.target.value)}
                            onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
                            style={{ marginBottom: '8px' }}
                        />
                        <div style={{ display: 'flex', gap: '5px' }}>
                            <Button color="secondary" size="sm" onClick={sendMessage} style={{ flex: 1 }}>Send (Admin)</Button>
                            <Button color="success" size="sm" onClick={askBot} style={{ flex: 1 }}>Ask Bot (AI)</Button>
                        </div>
                    </CardFooter>
                </Card>
            )}
        </div>
    );
};

export default ChatWidget;