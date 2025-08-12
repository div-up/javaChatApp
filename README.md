# Java Console Chat Application

A simple **two-way console chat application** built in Java using `Socket` programming.  
Supports real-time messaging between a server and a client over TCP.

---

## Features
- **Two-way communication** between server and client.
- **Multi-threaded** for simultaneous reading and writing.
- **Graceful shutdown** when `quit` is sent by either side.
- **Auto-flush** for instant message delivery.
- **Resource cleanup** to avoid memory leaks.
- Configurable **host** and **port**.

---

## Requirements
- **Java 8** or higher
- Basic knowledge of running Java programs from the terminal

---

## Project Structure
├── Server.java # Server-side application
├── Client.java # Client-side application
└── README.md # Project documentation
