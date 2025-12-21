# 🦁 Kafka & Microservices - The Ultimate Master Notes
**Project:** HolSync (Student & Notification Service)
**Tech Stack:** Spring Boot 3, Apache Kafka (KRaft Mode), Java 17+

---

# 🟢 SECTION 1: CORE CONCEPTS (THEORY)
*Based on Course Section 1 Syllabus: Introduction to Apache Kafka*

## 1. What is a Microservice?
* **Definition:** Ek architectural style jahan hum application ko chote-chote, independent services mein tod dete hain.
* **Key Characteristics:**
    * **Single Responsibility:** Har service sirf ek kaam karti hai (e.g., Payment Service, Order Service).
    * **Independently Deployable:** Aap "User Service" ko update kar sakte ho bina "Order Service" ko band kiye.
    * **Loosely Coupled:** Services aapas mein API ya Kafka ke through baat karti hain, direct Database connect nahi karti.

## 2. Microservice vs. Monolithic Application

| Feature | Monolithic Application | Microservices Architecture |
| :--- | :--- | :--- |
| **Structure** | Single, large codebase ("Big Ball of Mud"). | Multiple small, distinct codebases. |
| **Scaling** | **Vertical:** Ek hi server ki RAM/CPU badhani padti hai. | **Horizontal:** Sirf busy service ki multiple copies chala sakte hain. |
| **Fault Isolation** | Ek memory leak pure app ko crash kar deta hai. | Agar "Order" service fail ho jaye, tab bhi "Search" chalta rahega. |
| **Complexity** | Code mushkil hota hai, par setup aasaan. | Code aasaan hota hai, par setup (network/config) mushkil hota hai. |

## 3. Communication Patterns
Distributed systems mein baat karne ke 2 tareeke hain:
1.  **Synchronous (Blocking):**
    * **Protocol:** HTTP/REST, gRPC.
    * **Problem:** Agar Service B down hai, toh Service A bhi fail ho jayegi (Coupling). User ko wait karna padta hai.
2.  **Asynchronous (Non-Blocking):**
    * **Protocol:** Messaging (Apache Kafka).
    * **Benefit:** **Decoupling**. Producer ko farak nahi padta consumer zinda hai ya nahi. Wo bas message bhejta hai aur aage badhta hai.

## 4. Event-Driven Architecture (EDA)
* **Concept:** Services "Commands" (Order do) ki jagah "Events" (Order ho gaya) par react karti hain.
* **Flow:** `Producer` (Order Service) -> `Event` ("OrderPlaced") -> `Kafka` -> `Consumer` (Inventory Service).

## 5. Kafka Topics, Partitions & Offsets
* **Topic:** Messages rakhne ki category (e.g., `student-added-event-topic`). Ye ek Table ya Folder jaisa hai.
* **Partition:**
    * Kafka topic ko tukdon mein baant deta hai (Partition 0, 1, 2).
    * **Benefit:** **Scalability**. Har partition ko alag consumer parallel mein padh sakta hai.
* **Offset:** Partition ke andar message ka unique ID number (e.g., Message #5).

## 6. Ordering of Events
* **The Golden Rule:** Kafka order ki guarantee **sirf Partition level par** deta hai, pure Topic par nahi.
* **How to ensure order?** Hamesha same **Key** use karo (e.g., `student_id`).
* **Logic:** Agar key same hai (e.g., Student ID 101), toh Kafka hamesha usey same partition mein bhejega, jisse events ka sequence (Created -> Updated -> Deleted) sahi rahega.

---

# 🟠 SECTION 2: PRACTICAL IMPLEMENTATION
*Implementation of Synchronized Transactions & Reliability*

## 1. Setup & Commands (KRaft Mode)
*Hum Zookeeper use nahi kar rahe, modern KRaft mode use kar rahe hain.*

### 💻 Terminal Commands
**1. Start Kafka:**
```bash
bin/kafka-server-start.sh config/kraft/server.properties