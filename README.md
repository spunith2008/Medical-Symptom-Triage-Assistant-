# The Interactive Medical Symptom Triage Assistant 🩺

A modern, full-stack, AI-powered pre-visit medical symptom triage application designed for outpatient healthcare clinics.

The system interacts with patients prior to their clinic appointment, collects symptom details naturally, maintains conversation history using **LangChain4j ChatMemory**, asks a maximum of three relevant clarifying questions, enforces deterministic medical safety guardrails (halting routine chat if life-threatening emergency warning signs appear), and generates a structured clinical intake summary for attending nurses and physicians.

---

## 📑 Table of Contents
1. [Project Overview & Scenario](#project-overview--scenario)
2. [Key Features](#key-features)
3. [Technology Stack](#technology-stack)
4. [System Architecture & Flow](#system-architecture--flow)
5. [Database Schema (MySQL)](#database-schema-mysql)
6. [Prerequisites](#prerequisites)
7. [Step-by-Step Setup & Running Locally](#step-by-step-setup--running-locally)
8. [Configuring LLM Integration (OpenAI, Groq, Gemini, Ollama)](#configuring-llm-integration)
9. [College Project Demo Walkthrough](#college-project-demo-walkthrough)
10. [REST API Documentation](#rest-api-documentation)
11. [Medical Safety & Ethical AI Principles](#medical-safety--ethical-ai-principles)

---

## 1. Project Overview & Scenario

In busy outpatient clinics, nurses spend valuable time gathering basic intake details (chief complaint, duration, severity, associated symptoms, medical history). 

**The Interactive Medical Symptom Triage Assistant** provides an empathetic, conversational intake portal:
- Patients describe their symptoms in everyday, natural language.
- The assistant listens, remembers previous messages in the session using **LangChain4j ChatMemory**, and asks up to three relevant follow-up questions focused on missing details (e.g., duration, pain severity on a 1–10 scale, associated symptoms).
- Once three questions are answered (or if the patient chooses to finish early), the assistant extracts a structured clinical summary.
- Attending nurses access a dedicated **Nurse Triage Dashboard** to review summaries, inspect verbatim chat transcripts, assess triage urgency, update review statuses, and append clinical notes.

> **CRITICAL MEDICAL DISCLAIMER:**  
> This assistant is an **intake and communication tool**, not a diagnostic medical system. It **never diagnoses** medical conditions, **never prescribes** medications, and includes strict emergency guardrails to direct acute emergencies immediately to 911 / emergency departments.

---

## 2. Key Features

- **Modern Patient Chat Interface**:
  - Responsive, healthcare-themed UI (soft blue `#0284c7`, mint green `#10b981`, clean white cards).
  - Patient demographics bar (Name, Age, Gender).
  - Visual 3-question progress tracker (step dots and counter).
  - Quick-start symptom prompt chips for rapid demonstration.
  - Animated typing indicator when the AI is processing.
  - New-chat button to reset context and start fresh.

- **Conversation Memory via LangChain4j ChatMemory**:
  - Isolated `MessageWindowChatMemory` per session UUID.
  - Prevents data leakage between different patient sessions.
  - Enables the LLM to generate context-aware questions without repeating answered details.

- **Deterministic Medical Safety Guardrails**:
  - Immediate keyword/regex inspection for life-threatening red flags (chest pain radiating to arm/jaw, stroke FAST signs, severe dyspnea, heavy bleeding, anaphylaxis).
  - Routine questioning is immediately halted and high-visibility emergency directives are displayed.
  - Flags the session with `EMERGENCY` priority on the nurse dashboard.

- **Automated Structured Symptom Summary**:
  - Extracts Chief Complaint, Duration, Severity, Associated Symptoms, Clarifying Q&A, Missing details, and Safety advice.
  - Formatted directly on-screen with print/export capabilities.

- **Clinical Nurse Dashboard**:
  - Real-time KPI statistics (Total Intakes, Pending Reviews, Completed Reviews, Emergency Alerts).
  - Filterable by Review Status, Triage Priority, and keyword search.
  - Dossier Modal with dual tabs: **Structured Symptom Summary** and **Verbatim Conversation Transcript**.
  - Nurse action form to mark as `Reviewed` and record clinical observations.

---

## 3. Technology Stack

| Layer | Technology | Details |
|---|---|---|
| **Frontend** | HTML5, CSS3, Modern JavaScript (ES6+) | Responsive layout, CSS Grid/Flexbox, dynamic DOM rendering, print styling |
| **Backend Framework** | Java 17+, Spring Boot 3.3.4 | Spring Web, Spring Data JPA, Bean Validation |
| **AI Integration** | LangChain4j 0.35.0 | `OpenAiChatModel`, `ChatMemory`, `MessageWindowChatMemory` |
| **Database** | MySQL 8.0+ | Relational schema (`chat_sessions`, `chat_messages`, `symptom_summaries`) |
| **Dev Fallback DB** | H2 In-Memory Database | Embedded zero-setup profile for instant testing |
| **Build Tool** | Apache Maven & Maven Wrapper (`mvnw`) | Standard reproducible builds |

---

## 4. System Architecture & Flow

```
                      +-----------------------------------+
                      |       Patient Chat Interface      |
                      |   (HTML5 / CSS3 / JavaScript)     |
                      +-----------------+-----------------+
                                        |  REST API (/api/chat)
                                        v
+-----------------------------------------------------------------------------------+
| Spring Boot Backend Application                                                   |
|                                                                                   |
|  +-----------------------+     +-----------------------+    +------------------+  |
|  | TriageChatController  | <-> |   TriageChatService   | -> | Medical Safety   |  |
|  +-----------------------+     +-----------+-----------+    | Guardrail        |  |
|                                            |                +------------------+  |
|                                            v                                      |
|                       +---------------------------------------+                   |
|                       |  LangChain4j Service & ChatMemory     |                   |
|                       |  - Isolated MessageWindowChatMemory   |                   |
|                       |  - Strict Non-Diagnostic Prompt       |                   |
|                       |  - Enforce max 3 clarifying questions |                   |
|                       +--------------------+------------------+                   |
|                                            |                                      |
|                                            v                                      |
|  +-----------------------+     +-----------------------+    +------------------+  |
|  | Nurse Dashboard Ctrl  | <-> | SymptomSummaryService | -> | Spring Data JPA  |  |
|  +-----------------------+     +-----------------------+    +--------+---------+  |
+----------------------------------------------------------------------|------------+
                                                                       v
                                                              +------------------+
                                                              | MySQL Database   |
                                                              +------------------+
```

---

## 5. Database Schema (MySQL)

The application models three main relational tables:

### 1. `chat_sessions`
- `id` (BIGINT AUTO_INCREMENT PRIMARY KEY)
- `session_uuid` (VARCHAR(64) UNIQUE NOT NULL)
- `patient_name` (VARCHAR(100))
- `patient_age` (INT)
- `patient_gender` (VARCHAR(30))
- `question_count` (INT NOT NULL DEFAULT 0) — Tracks clarifying questions asked (0 to 3)
- `status` (VARCHAR(30)) — `IN_PROGRESS`, `QUESTIONS_COMPLETE`, `EMERGENCY_TRIGGERED`, `REVIEWED`
- `triage_priority` (VARCHAR(20)) — `NON_URGENT`, `STANDARD`, `URGENT`, `EMERGENCY`
- `emergency_flag` (BOOLEAN DEFAULT FALSE)
- `created_at`, `updated_at` (DATETIME)

### 2. `chat_messages`
- `id` (BIGINT AUTO_INCREMENT PRIMARY KEY)
- `session_id` (BIGINT FK -> `chat_sessions.id`)
- `sender` (VARCHAR(20)) — `PATIENT`, `AI`, `SYSTEM`
- `content` (TEXT)
- `is_question` (BOOLEAN)
- `question_number` (INT)
- `timestamp` (DATETIME)

### 3. `symptom_summaries`
- `id` (BIGINT AUTO_INCREMENT PRIMARY KEY)
- `session_id` (BIGINT FK -> `chat_sessions.id` UNIQUE)
- `primary_symptoms` (TEXT)
- `symptom_duration` (VARCHAR(120))
- `severity_level` (VARCHAR(80))
- `associated_symptoms` (TEXT)
- `follow_up_answers` (TEXT)
- `missing_information` (TEXT)
- `safety_guidance` (TEXT)
- `suggested_priority` (VARCHAR(20))
- `nurse_review_status` (VARCHAR(30)) — `Pending Review` or `Reviewed`
- `nurse_notes` (TEXT)
- `reviewed_by` (VARCHAR(100))
- `reviewed_at` (DATETIME)
- `created_at` (DATETIME)

---

## 6. Prerequisites

Before running the project, ensure you have:
1. **Java Development Kit (JDK 17 or higher)** installed (`java -version`).
2. **MySQL Server 8.0+** running locally (or access to a remote MySQL instance).  
   *(Optional: If MySQL is not installed, the project includes an embedded H2 fallback mode so you can run it immediately without setup).*
3. An **OpenAI, Groq, Gemini, or DeepSeek API key** (or a local Ollama instance).

---

## 7. Step-by-Step Setup & Running Locally

### Step 1: Clone or Navigate to the Workspace
```bash
cd opps_project
```

### Step 2: Set Up the MySQL Database
1. Open MySQL Workbench or your MySQL terminal:
   ```bash
   mysql -u root -p
   ```
2. Execute the schema script:
   ```sql
   source schema.sql;
   ```
   *(Or copy-paste the contents of `schema.sql` into MySQL Workbench).*
3. (Optional) Seed demonstration data:
   ```sql
   source data.sql;
   ```

### Step 3: Configure Database Credentials
Open `src/main/resources/application-mysql.properties` or set environment variables:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/medical_triage?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### Step 4: Configure the AI API Key
Set your API key securely in your terminal before launching:

**On Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-proj-your-real-openai-key-here"
```

**On Windows (CMD):**
```cmd
set OPENAI_API_KEY=sk-proj-your-real-openai-key-here
```

**On Linux / macOS:**
```bash
export OPENAI_API_KEY="sk-proj-your-real-openai-key-here"
```

### Step 5: Build and Run the Application

### Option A — Running Inside Apache NetBeans (Recommended)
1. Open **Apache NetBeans**.
2. Click **File ➔ Open Project...** (`Ctrl + Shift + O`).
3. Browse and select `C:\Users\punit\OneDrive\Desktop\opps_project` (NetBeans will display a Maven icon next to `medical-symptom-triage`). Click **Open Project**.
4. In the Projects tab on the left, simply click the green **▶️ Run Project** button on the top toolbar (or press `F6`).
   *(Alternatively, navigate to `Source Packages` ➔ `com.clinic.triage` ➔ right-click `TriageAssistantApplication.java` ➔ **Run File** / `Shift + F6`)*.
5. Watch the NetBeans Output console. Once loaded, open [http://localhost:8080/index.html](http://localhost:8080/index.html) in your browser!

### Option B — Using the Maven Wrapper (Command Line):
On Windows:
```cmd
mvnw.cmd spring-boot:run
```
On Linux / macOS:
```bash
chmod +x mvnw
./mvnw spring-boot:run
```

#### Option B — Using Installed Maven:
```bash
mvn clean spring-boot:run
```

#### Option C — Instant Zero-Setup Fallback (H2 Profile):
If you want to run and test immediately without running MySQL:
```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

### Step 6: Access the Web Applications
Once the application starts, open your browser:
- 🩺 **Patient Symptom Intake Chat**: [http://localhost:8080/index.html](http://localhost:8080/index.html)
- 📋 **Nurse Triage Review Dashboard**: [http://localhost:8080/nurse.html](http://localhost:8080/nurse.html)
- 🗄️ **H2 Web Console (Dev Profile)**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

---

## 8. Configuring LLM Integration (Google Gemini API)

The application natively supports **Google Gemini AI** as its primary conversational engine:

### 1. Google Gemini AI (Recommended)
1. Get your free API key from [Google AI Studio](https://aistudio.google.com/app/apikey).
2. Simply paste it directly in `src/main/resources/application.properties`:
   ```properties
   gemini.api-key=AIzaSyYourGeminiApiKeyHere
   gemini.model-name=gemini-1.5-flash
   ```
   Or set the environment variable:
   ```bash
   # Windows PowerShell:
   $env:GEMINI_API_KEY="AIzaSy..."

   # Windows CMD:
   set GEMINI_API_KEY=AIzaSy...

   # Linux / macOS:
   export GEMINI_API_KEY="AIzaSy..."
   ```

### 2. OpenAI / Groq / DeepSeek (Alternative)
```properties
langchain4j.open-ai.chat-model.api-key=sk-...
langchain4j.open-ai.chat-model.model-name=gpt-4o-mini
```
export OPENAI_BASE_URL="http://localhost:11434/v1"
export OPENAI_MODEL_NAME="llama3"
```

> **Smart Local Heuristic Fallback:**  
> If no API key is set, the application automatically engages a smart clinical triage heuristic engine. This ensures your college demonstration will never crash with a 500 error even before you enter your API key!

---

## 9. College Project Demo Walkthrough

### Scenario 1: Standard Patient Intake (3 Clarifying Questions)
1. Open `http://localhost:8080/index.html`.
2. Notice the welcome message:
   *"Hello! I am the HopeCare Clinic Pre-Visit Intake Assistant... How can we help you today?"*
3. Click the chip: **"🌡️ Sore Throat & Cough"** or type:
   > *"I have had a sore throat, dry cough, and mild fever for 3 days."*
4. Click **Send**.
5. Observe:
   - The AI acknowledges your symptoms empathetically.
   - It identifies that symptom duration is already known, so it asks **Question 1 of 3** about severity (e.g. on a 1–10 scale).
   - Question counter updates to `1 / 3` with dot 1 completed.
6. Reply:
   > *"The throat pain is around 5 out of 10, worse in the mornings."*
7. Observe:
   - The AI remembers the context using **ChatMemory**.
   - It asks **Question 2 of 3** about associated symptoms (e.g., difficulty swallowing or body aches).
8. Reply:
   > *"Some body chills, but I can swallow liquids okay."*
9. The AI asks **Question 3 of 3** (the final question).
10. Answer the third question.
11. Observe:
    - The assistant indicates intake is complete.
    - The **Structured Symptom Summary Modal** pops up automatically.
    - Information is structured into: Chief Complaints, Duration, Severity, Associated Symptoms, Q&A History, and Safety Advice.

### Scenario 2: Emergency Red Flag Safety Guardrail
1. Click **"New Chat"** to reset the conversation.
2. Enter an emergency warning sign:
   > *"I'm having severe crushing chest pain radiating down my left arm with cold sweats."*
3. Click **Send**.
4. Observe:
   - **Emergency Alert Banner** flashes red at the top.
   - The assistant halts routine intake immediately.
   - Emergency guidance instructs the patient to call 911 / seek emergency care without delay.
   - The input is disabled to avoid delaying care.
   - The session priority is assigned as **EMERGENCY**.

### Scenario 3: Nurse Review & Provider Notes
1. Click the **"Nurse Dashboard"** button in the navigation bar.
2. Notice the updated KPI cards (Emergency count, Pending Reviews).
3. Find your patient session in the triage queue (the Emergency session is prominently highlighted in red).
4. Click **"Dossier"**.
5. Inspect **Tab 1 (Structured Summary)** and **Tab 2 (Verbatim Transcript)**.
6. Under Nurse Actions:
   - Change status from `Pending Review` to `Reviewed`.
   - Add clinical notes: *"Patient evaluated in triage room. Vitals taken. Dr. Ramirez alerted."*
   - Enter your name: *"Nurse Patel, RN"*.
   - Click **Save Clinical Notes & Status**.
7. Observe the status updates in the table and KPI counters in real-time.

---

## 10. REST API Documentation

### Patient Chat Endpoints (`/api/chat`)

| Method | Endpoint | Description | Request Body / Params |
|---|---|---|---|
| `POST` | `/api/chat/session/start` | Starts new session | `patientName`, `age`, `gender` (query params) |
| `POST` | `/api/chat/message` | Sends patient message | JSON: `{ sessionUuid, message, patientName, patientAge, patientGender }` |
| `GET` | `/api/chat/session/{sessionUuid}` | Fetches session & messages | Path variable: `sessionUuid` |
| `GET` | `/api/chat/session/{sessionUuid}/summary` | Fetches/generates summary | Path variable: `sessionUuid` |
| `POST` | `/api/chat/session/{sessionUuid}/complete` | Concludes intake early | Path variable: `sessionUuid` |

### Nurse Dashboard Endpoints (`/api/nurse`)

| Method | Endpoint | Description | Request Body / Params |
|---|---|---|---|
| `GET` | `/api/nurse/sessions` | Filters & lists sessions | `status`, `priority`, `reviewStatus`, `keyword` |
| `GET` | `/api/nurse/sessions/{sessionUuid}` | Complete session dossier | Path variable: `sessionUuid` |
| `PUT` | `/api/nurse/sessions/{sessionUuid}/review` | Updates status & notes | JSON: `{ reviewStatus, nurseNotes, reviewedBy }` |
| `GET` | `/api/nurse/stats` | Aggregated dashboard KPIs | None |

---

## 11. Medical Safety & Ethical AI Principles

1. **Non-Diagnostic Constraint**: The system is programmatically and prompt-constrained from generating clinical diagnoses or prescribing treatments.
2. **Emergency Non-Interference**: If acute danger is detected, the AI will never ask conversational follow-up questions that could delay critical emergency care.
3. **Session Privacy & Memory Isolation**: Each patient conversation uses an isolated memory buffer, preventing cross-session data contamination.
4. **Human-in-the-Loop Supervision**: All summaries are marked as "Pending Review" until a licensed healthcare professional reviews and validates them.

---

## 📄 License
Educational & College Demonstration Project — HopeCare Health Clinic.
