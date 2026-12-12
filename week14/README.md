# Week 14
javac *.java
Terminal 1: java ChatServer 5000
Terminal 2: java ChatClient localhost 5000 Anna
Terminal 3: java ChatClient localhost 5000 Ivan
Messages broadcast to all connected clients, /users returns online count, /quit disconnects. UTF-8; per-client thread and receiving thread. Plain TCP for educational local usage; no authentication or encryption.
