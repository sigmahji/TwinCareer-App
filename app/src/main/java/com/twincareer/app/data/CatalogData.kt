package com.twincareer.app.data

data class SprintPlaybook(
    val focus: String,
    val tasks: List<String>,
    val deliverable: String,
)

object CatalogData {
    val localMarketCatalog: List<JobOpportunity> = listOf(
        JobOpportunity(
            id = "job_1",
            title = "Junior Android / Mobile Developer",
            company = "Systems Limited (Mobility Division)",
            city = "Islamabad",
            cityDisplay = "Islamabad / Hybrid",
            salaryPkr = "PKR 100,000 – 140,000 / mo",
            workMode = "Hybrid (Blue Area / Remote)",
            description = "Build next-generation Android fintech and enterprise mobility applications. Collaborate with mobile architects using Kotlin, Jetpack Compose declarative UI, REST API integration, offline-first Room persistence, and clean MVVM architecture.",
            requiredSkills = listOf(
                "Kotlin",
                "Java",
                "Jetpack Compose",
                "REST APIs",
                "Git",
                "Android SDK",
                "MVVM Architecture",
                "Room Database",
            ),
            niceToHave = listOf("Coroutines", "Dagger-Hilt", "Firebase", "Unit Testing"),
        ),
        JobOpportunity(
            id = "job_2",
            title = "Associate Full-Stack / Python Backend Engineer",
            company = "Arbisoft / VentureDive Labs",
            city = "Lahore",
            cityDisplay = "Lahore / Remote",
            salaryPkr = "PKR 120,000 – 170,000 / mo",
            workMode = "Remote / Lahore Tech Hub",
            description = "Engineer high-throughput backend services and scalable APIs for global SaaS clients. Build asynchronous Python microservices with FastAPI, design normalized PostgreSQL schemas via SQLAlchemy, containerize deployments with Docker, and maintain CI-ready pytest suites.",
            requiredSkills = listOf(
                "Python",
                "FastAPI",
                "PostgreSQL",
                "Docker",
                "Git",
                "SQLAlchemy",
                "RESTful APIs",
                "Unit Testing (pytest)",
            ),
            niceToHave = listOf("Redis", "Celery", "Linux CLI", "GitHub Actions"),
        ),
        JobOpportunity(
            id = "job_3",
            title = "AI / Data Science Intern",
            company = "Data Insights & HealthAI Hub",
            city = "Rawalpindi",
            cityDisplay = "Rawalpindi / Onsite",
            salaryPkr = "PKR 65,000 – 95,000 / mo",
            workMode = "Onsite (Rawalpindi Cantt)",
            description = "Join our applied AI engineering team building clinical analytics and RAG assistants. Work hands-on with Python, Pandas, NumPy, Scikit-learn, LangChain pipelines, analytical SQL queries, and visual model evaluation dashboards.",
            requiredSkills = listOf(
                "Python",
                "Pandas",
                "NumPy",
                "Scikit-learn",
                "LangChain",
                "SQL",
                "Git",
                "Data Visualization",
            ),
            niceToHave = listOf("Vector Databases (FAISS/Chroma)", "PyTorch", "FastAPI", "HuggingFace"),
        ),
        JobOpportunity(
            id = "job_4",
            title = "Junior Frontend Engineer",
            company = "10Pearls / Contour Software",
            city = "Islamabad",
            cityDisplay = "Islamabad / Hybrid",
            salaryPkr = "PKR 95,000 – 135,000 / mo",
            workMode = "Hybrid (G-8 Markaz / Islamabad)",
            description = "Craft accessible, responsive enterprise web dashboards for North American and MENA clients. Develop modular UI components with React, TypeScript, and Tailwind CSS, integrate REST/JSON APIs, manage client state cleanly, and ensure cross-browser performance.",
            requiredSkills = listOf(
                "React",
                "TypeScript",
                "JavaScript (ES6+)",
                "Tailwind CSS",
                "API Integration",
                "HTML5/CSS3",
                "Git",
                "State Management",
            ),
            niceToHave = listOf("Next.js", "Redux Toolkit", "Playwright", "Accessibility (WCAG)"),
        ),
        JobOpportunity(
            id = "job_5",
            title = "Junior DevOps / Cloud Engineer",
            company = "Devsinc / Systems Cloud Ops",
            city = "Lahore",
            cityDisplay = "Lahore / Hybrid",
            salaryPkr = "PKR 115,000 – 160,000 / mo",
            workMode = "Hybrid (Gulberg / DHA Phase 6)",
            description = "Automate containerized deployments, cloud observability, and CI/CD delivery pipelines for SaaS teams. Work daily with Docker, Linux CLI, GitHub Actions CI/CD, AWS foundational services, Python automation scripts, and SQL backups.",
            requiredSkills = listOf(
                "Docker",
                "Linux CLI",
                "Git",
                "CI/CD",
                "AWS",
                "Python",
                "SQL",
            ),
            niceToHave = listOf("Kubernetes", "Terraform", "Nginx", "Prometheus"),
        ),
        JobOpportunity(
            id = "job_6",
            title = "Junior Flutter / Cross-Platform Mobile Developer",
            company = "Afiniti / Tkxel Mobility",
            city = "Islamabad",
            cityDisplay = "Islamabad / Remote",
            salaryPkr = "PKR 105,000 – 145,000 / mo",
            workMode = "Remote / Islamabad I-8 Hub",
            description = "Deliver sleek iOS and Android apps from a single Flutter codebase. Build responsive Material 3 screens, integrate REST APIs and Firebase Auth/Firestore, manage reactive state cleanly, and collaborate via Git workflows.",
            requiredSkills = listOf(
                "Flutter",
                "REST APIs",
                "Firebase",
                "State Management",
                "Git",
                "SQLite",
            ),
            niceToHave = listOf("Dart", "Riverpod / Bloc", "CI/CD", "Unit Testing"),
        ),
    )

    val demoPrimaryRawText = """
        NATIONAL UNIVERSITY OF COMPUTER AND EMERGING SCIENCES (FAST-NUCES)
        Islamabad Campus - Department of Computer Science
        OFFICIAL ACADEMIC TRANSCRIPT & PORTFOLIO SUMMARY

        Candidate Name: Hamza Tariq
        Degree Program: Bachelor of Science in Computer Science (BS CS)
        Current Standing: 7th Semester (Senior Undergraduate)
        Cumulative GPA: 3.42 / 4.00

        CORE COURSEWORK:
        - CS2001 Object Oriented Programming (A)
        - CS2004 Data Structures & Algorithms (A-)
        - CS3002 Database Systems (A)
        - CS3005 Web Technologies (A)
        - CS2006 Operating Systems (B+)
        - CS3009 Computer Networks (B+)
        - CS4001 Software Engineering (A-)
        - CS4012 Artificial Intelligence (B+)

        TECHNICAL SKILLS:
        Python, C++, Java, JavaScript, React, SQL, MySQL, Git, HTML5/CSS3, REST APIs, Linux CLI
    """.trimIndent()

    val demoPrimaryTwin = DigitalTwin(
        name = "Hamza Tariq",
        institution = "FAST-NUCES Islamabad",
        degree = "BS Computer Science",
        gpa = "3.42 / 4.00",
        experienceLevel = "Senior Undergraduate (7th Semester)",
        strengthsSummary = "High-performing Computer Science undergraduate with strong command of Object-Oriented Programming, Data Structures, and Relational Database Systems. Proven track record shipping full-stack web and Python academic prototypes using React, SQL, and Git.",
        coreCompetencies = listOf(
            "Python",
            "C++",
            "Java",
            "JavaScript",
            "React",
            "SQL",
            "MySQL",
            "Git",
            "HTML5/CSS3",
            "REST APIs",
            "Linux CLI",
        ),
        theoreticalFoundations = listOf(
            "Object-Oriented Programming & SOLID Design",
            "Data Structures & Algorithmic Complexity",
            "Relational Database Design & Normalization (3NF)",
            "Web Technologies & Client-Server Architecture",
            "Operating Systems & Concurrency",
            "Software Engineering & Agile Delivery",
        ),
        coursework = listOf(
            "Object Oriented Programming (A)",
            "Data Structures & Algorithms (A-)",
            "Database Systems (A)",
            "Web Technologies (A)",
            "Operating Systems (B+)",
            "Computer Networks (B+)",
            "Software Engineering (A-)",
            "Artificial Intelligence (B+)",
        ),
        projects = listOf(
            ProjectItem(
                name = "Campus SwiftCart E-Commerce Platform",
                tech = "React, Node.js, MySQL, REST APIs, JWT",
                bullets = listOf(
                    "Built a responsive university marketplace with an 8-table normalized MySQL schema and role-based JWT authentication.",
                    "Implemented asynchronous cart management and RESTful checkout endpoints validated across 150+ test cases.",
                ),
            ),
            ProjectItem(
                name = "Hospital OPD Appointment Scheduler",
                tech = "Python, SQL, MySQL Triggers & Views",
                bullets = listOf(
                    "Architected a 3NF clinical scheduling database with 12 stored procedures reducing appointment lookup latency by 35%.",
                    "Developed a Python client interface maintaining ACID transaction integrity across 500+ patient records.",
                ),
            ),
            ProjectItem(
                name = "High-Performance Graph Pathfinding Engine",
                tech = "C++, A* Search, Dijkstra, Data Structures",
                bullets = listOf(
                    "Implemented A* and Dijkstra solvers over 10,000-node weighted graphs achieving sub-15ms average route calculation.",
                ),
            ),
        ),
    )

    val demoSecondaryRawText = """
        NATIONAL UNIVERSITY OF SCIENCES & TECHNOLOGY (NUST - SEECS)
        Candidate Name: Ayesha Khan
        Degree Program: BE Software Engineering (8th Semester)
        CGPA: 3.68 / 4.00
        Technical Skills: Python, Pandas, NumPy, SQL, PostgreSQL, JavaScript, HTML5/CSS3, Tailwind CSS, Git, REST APIs
    """.trimIndent()

    val demoSecondaryTwin = DigitalTwin(
        name = "Ayesha Khan",
        institution = "NUST SEECS Islamabad",
        degree = "BE Software Engineering",
        gpa = "3.68 / 4.00",
        experienceLevel = "Final Year Senior / Associate Ready",
        strengthsSummary = "Distinction-standing NUST Software Engineering senior combining statistical machine learning rigor with clean full-stack architecture. Experienced in Python data pipelines, PostgreSQL modeling, and modern Tailwind web interfaces.",
        coreCompetencies = listOf(
            "Python",
            "Pandas",
            "NumPy",
            "SQL",
            "PostgreSQL",
            "JavaScript",
            "HTML5/CSS3",
            "Tailwind CSS",
            "Git",
            "REST APIs",
        ),
        theoreticalFoundations = listOf(
            "Machine Learning & Statistical Modeling",
            "Software Design & Architecture",
            "Relational Database Design & Query Optimization",
            "Data Structures & Algorithms",
            "Probability & Applied Statistics",
        ),
        coursework = listOf(
            "Machine Learning (A)",
            "Database Systems (A)",
            "Data Structures & Algorithms (A)",
            "Software Design & Architecture (A-)",
            "Web Engineering (A)",
            "Probability & Statistics (A-)",
        ),
        projects = listOf(
            ProjectItem(
                name = "Urdu News Sentiment & Verification Engine",
                tech = "Python, Pandas, NumPy, NLP Preprocessing",
                bullets = listOf(
                    "Curated and cleaned 18,000 Roman-Urdu headlines using Pandas and vectorized pipelines reaching 87% validation accuracy.",
                ),
            ),
            ProjectItem(
                name = "SEECS Smart Lab Inventory Portal",
                tech = "PostgreSQL, JavaScript, Tailwind CSS, REST APIs",
                bullets = listOf(
                    "Digitized equipment checkouts for 4 university labs using PostgreSQL indexing and responsive Tailwind dashboards.",
                ),
            ),
        ),
    )

    val knownTechSkills = listOf(
        "Python", "Java", "Kotlin", "C++", "C#", "JavaScript", "TypeScript",
        "SQL", "PostgreSQL", "MySQL", "MongoDB", "SQLite",
        "React", "Next.js", "Vue.js", "Angular", "Node.js", "Express.js",
        "FastAPI", "Django", "Flask", "Spring Boot",
        "HTML5/CSS3", "Tailwind CSS", "Bootstrap",
        "Jetpack Compose", "Android SDK", "Flutter", "React Native",
        "MVVM Architecture", "Room Database",
        "REST APIs", "GraphQL", "Docker", "Kubernetes", "Git", "Linux CLI",
        "AWS", "Firebase", "SQLAlchemy", "Redis",
        "Pandas", "NumPy", "Scikit-learn", "PyTorch", "TensorFlow", "LangChain",
        "Data Visualization", "Unit Testing (pytest)", "State Management", "CI/CD",
    )

    val skillSynonyms: Map<String, List<String>> = mapOf(
        "rest apis" to listOf("restful apis", "rest api", "api integration", "rest api integration", "apis"),
        "restful apis" to listOf("rest apis", "rest api", "api integration", "rest api integration"),
        "api integration" to listOf("rest apis", "restful apis", "rest api integration"),
        "javascript (es6+)" to listOf("javascript", "js", "es6"),
        "javascript" to listOf("javascript (es6+)", "js", "es6"),
        "react" to listOf("react.js", "reactjs"),
        "html5/css3" to listOf("html", "html5", "css", "css3", "html/css"),
        "tailwind css" to listOf("tailwind", "tailwindcss"),
        "sql" to listOf("mysql", "postgresql", "sqlite", "relational databases"),
        "postgresql" to listOf("postgres", "psql"),
        "unit testing (pytest)" to listOf("pytest", "unit testing", "automated testing"),
        "state management" to listOf("redux", "zustand", "context api", "tanstack query"),
        "data visualization" to listOf("matplotlib", "seaborn", "plotly", "power bi"),
        "android sdk" to listOf("android", "android studio", "android development"),
        "mvvm architecture" to listOf("mvvm", "clean architecture"),
        "room database" to listOf("room", "room db", "androidx room"),
        "linux cli" to listOf("linux", "bash", "unix"),
    )

    val skillPlaybooks: Map<String, SprintPlaybook> = mapOf(
        "FastAPI" to SprintPlaybook(
            focus = "Async REST Architecture with FastAPI & Pydantic v2",
            tasks = listOf(
                "Scaffold a modular FastAPI service with APIRouter, Pydantic v2 schemas, and automatic Swagger OpenAPI docs.",
                "Implement dependency injection, JWT bearer authentication, and structured HTTPException envelopes.",
                "Benchmark async vs sync handlers with uvicorn workers and push tagged milestone commit.",
            ),
            deliverable = "Interactive Swagger UI (/docs) exposing 6 validated CRUD + auth endpoints.",
        ),
        "PostgreSQL" to SprintPlaybook(
            focus = "Production Relational Modeling in PostgreSQL",
            tasks = listOf(
                "Translate ERD into normalized 3NF PostgreSQL tables with foreign keys, CHECK constraints, and B-Tree indexes.",
                "Write parameterized analytical CTE & window-function queries and audit plans using EXPLAIN ANALYZE.",
                "Add reproducible CLI seed scripts and connection pool settings.",
            ),
            deliverable = "Versioned SQL migration & seed suite with indexed query benchmarks.",
        ),
        "Docker" to SprintPlaybook(
            focus = "Containerization & Multi-Service Docker Compose",
            tasks = listOf(
                "Author a lean multi-stage Dockerfile with slim base images, .dockerignore, and a non-root runtime user.",
                "Write docker-compose.yml linking API, database, healthchecks, and persistent volumes.",
                "Verify zero-config onboarding (docker compose up --build) on a clean terminal.",
            ),
            deliverable = "Production-ready Dockerfile + docker-compose.yml running the full stack locally.",
        ),
        "SQLAlchemy" to SprintPlaybook(
            focus = "ORM Data Access Layer with SQLAlchemy 2.0 & Alembic",
            tasks = listOf(
                "Define typed SQLAlchemy 2.0 mapped models, relationships, and clean repository methods.",
                "Configure Alembic schema migrations and verify upgrade head / downgrade -1 cycles.",
                "Eliminate N+1 query bottlenecks using selectinload eager loading.",
            ),
            deliverable = "Typed Repository layer with automated Alembic schema migrations.",
        ),
        "Unit Testing (pytest)" to SprintPlaybook(
            focus = "Automated API & Unit Verification with Pytest",
            tasks = listOf(
                "Configure pytest fixtures with isolated test database transactions and FastAPI TestClient.",
                "Write 12+ unit & integration tests covering happy paths, 422 validation errors, and auth guards.",
                "Run pytest coverage targeting >= 85% and attach a GitHub Actions workflow.",
            ),
            deliverable = "Green pytest --cov suite running automatically in GitHub Actions CI.",
        ),
        "Kotlin" to SprintPlaybook(
            focus = "Idiomatic Kotlin, Null-Safety & Coroutines",
            tasks = listOf(
                "Master Kotlin data classes, sealed UI states, extension functions, and scope functions.",
                "Implement structured concurrency using CoroutineScope, suspend functions, and StateFlow.",
                "Refactor legacy code into null-safe Kotlin with unit-tested ViewModel state reducers.",
            ),
            deliverable = "Clean Kotlin domain & repository module with StateFlow emitters.",
        ),
        "Jetpack Compose" to SprintPlaybook(
            focus = "Declarative Android UI with Jetpack Compose & Material 3",
            tasks = listOf(
                "Build reusable Material 3 Composables (LazyColumn, Scaffold, Cards) with unidirectional state hoisting.",
                "Collect ViewModel StateFlow safely across loading, success, and error UI states.",
                "Add smooth AnimatedVisibility transitions and dark theme support.",
            ),
            deliverable = "3-screen Material 3 Jetpack Compose prototype with screenshots in README.",
        ),
        "Android SDK" to SprintPlaybook(
            focus = "Android Lifecycle, Permissions & Networking",
            tasks = listOf(
                "Configure Gradle Kotlin DSL, AndroidManifest permissions, and lifecycle-aware components.",
                "Integrate REST JSON fetching with timeout guards, retry UX, and offline error recovery.",
                "Verify rotation & configuration changes preserve UI state cleanly.",
            ),
            deliverable = "Compiled debug APK consuming live REST JSON data with resilient retry.",
        ),
        "MVVM Architecture" to SprintPlaybook(
            focus = "Clean MVVM & Repository Pattern Separation",
            tasks = listOf(
                "Structure packages cleanly into ui/, viewmodel/, data/repository/, and data/remote/.",
                "Expose immutable StateFlow<UiState> from ViewModel and keep business logic out of Composables.",
                "Write JUnit tests validating ViewModel state transitions against a fake Repository.",
            ),
            deliverable = "Architecture diagram + unit-tested MVVM Repository separation on GitHub.",
        ),
        "Room Database" to SprintPlaybook(
            focus = "Offline-First Persistence with Android Room",
            tasks = listOf(
                "Define @Entity, @Dao, and @Database schemas exposing reactive Flow<List<T>> streams.",
                "Build single-source-of-truth local caching syncing remote API results into Room.",
                "Verify full offline persistence by toggling Airplane Mode on Android Emulator.",
            ),
            deliverable = "Offline-first Room caching module verified with DAO persistence tests.",
        ),
        "Pandas" to SprintPlaybook(
            focus = "Exploratory Data Analysis & Cleaning with Pandas",
            tasks = listOf(
                "Ingest multi-table datasets, resolve missing values, outliers, and datetime parsing vectorially.",
                "Run grouped KPI aggregations (groupby, pivot_table, rolling windows) over realistic healthcare data.",
                "Package cleaning logic into a reusable Python module with schema assertions.",
            ),
            deliverable = "Clean EDA notebook + reusable preprocess.py data pipeline.",
        ),
        "NumPy" to SprintPlaybook(
            focus = "Vectorized Numerical Computing with NumPy",
            tasks = listOf(
                "Replace Python loops with NumPy broadcasting, boolean masks, and matrix operations.",
                "Implement cosine similarity and z-score feature scaling from scratch in NumPy.",
                "Benchmark execution speedup comparing naive loops vs vectorized arrays.",
            ),
            deliverable = "Benchmarked NumPy similarity & vector math utility module.",
        ),
        "Scikit-learn" to SprintPlaybook(
            focus = "End-to-End ML Pipelines & Cross-Validation",
            tasks = listOf(
                "Build leakage-free Pipeline + ColumnTransformer combining scalers, encoders, and models.",
                "Benchmark Logistic Regression, Random Forest, and Gradient Boosting via StratifiedKFold.",
                "Evaluate F1, ROC-AUC, and confusion matrix; serialize best model via joblib.",
            ),
            deliverable = "Trained Scikit-learn pipeline artifact + metric benchmark table.",
        ),
        "LangChain" to SprintPlaybook(
            focus = "Applied RAG Agents & Structured Outputs with LangChain",
            tasks = listOf(
                "Chunk domain PDFs, compute embeddings, and index them in a local FAISS/Chroma vector store.",
                "Wire a Retrieval-Augmented Generation chain enforcing source citations and JSON output.",
                "Run a 10-query groundedness evaluation measuring citation accuracy.",
            ),
            deliverable = "Working RAG Q&A assistant over Pakistani domain PDFs with citations.",
        ),
        "Data Visualization" to SprintPlaybook(
            focus = "Executive Data Storytelling & Visual Diagnostics",
            tasks = listOf(
                "Build crisp diagnostic visuals: distributions, correlation heatmaps, ROC curves, feature importance.",
                "Annotate key insights clearly with units and executive takeaways.",
                "Export high-DPI visual report charts to your GitHub portfolio README.",
            ),
            deliverable = "Portfolio analytics report featuring 5 annotated diagnostic charts.",
        ),
        "TypeScript" to SprintPlaybook(
            focus = "Strict TypeScript for Scalable Frontend Engineering",
            tasks = listOf(
                "Enable strict mode and model API DTOs, discriminated union UI states, and typed hooks.",
                "Type component props, form handlers, and async API services with zero any escape hatches.",
                "Verify clean tsc --noEmit compilation across the full workspace.",
            ),
            deliverable = "Zero-warning strict TypeScript dashboard & typed API client.",
        ),
        "Tailwind CSS" to SprintPlaybook(
            focus = "Responsive Design Systems with Tailwind CSS",
            tasks = listOf(
                "Build a mobile-first dashboard grid with consistent spacing scale and dark mode tokens.",
                "Polish focus-visible rings, loading skeletons, and empty states for enterprise UX.",
                "Audit responsive breakpoints across 375px, 768px, and 1440px screens.",
            ),
            deliverable = "Responsive UI component kit supporting Light & Dark themes.",
        ),
        "State Management" to SprintPlaybook(
            focus = "Predictable Client & Async State Architecture",
            tasks = listOf(
                "Separate server-cache state (loading, error, retry) cleanly from local UI filter state.",
                "Build a modular store with persistence and optimistic updates.",
                "Eliminate redundant re-renders with memoized selectors.",
            ),
            deliverable = "Modular state store handling filters, optimistic toggles, and persistence.",
        ),
        "API Integration" to SprintPlaybook(
            focus = "Resilient API Integration & Error Recovery",
            tasks = listOf(
                "Implement centralized async API service with request timeouts and AbortController cleanup.",
                "Add debounced search, pagination, skeleton loaders, and clear retry buttons.",
                "Simulate 500 server failures and offline states to verify graceful UX.",
            ),
            deliverable = "Resilient API layer wired to live searchable dashboard views.",
        ),
        "CI/CD" to SprintPlaybook(
            focus = "Automated Build, Test & Release Pipelines with GitHub Actions",
            tasks = listOf(
                "Author a .github/workflows/ci.yml running linting, unit tests, and container verification on every PR.",
                "Configure dependency caching, branch protection checks, and environment secrets hygiene.",
                "Add a release workflow producing tagged build artifacts automatically.",
            ),
            deliverable = "Green GitHub Actions CI/CD workflow badge on a public repository.",
        ),
        "AWS" to SprintPlaybook(
            focus = "Cloud Foundations: EC2, S3, IAM & Least-Privilege Deployments",
            tasks = listOf(
                "Configure IAM least-privilege roles, security groups, and an S3 asset bucket with lifecycle rules.",
                "Deploy a containerized API to cloud compute with HTTPS reverse proxy and health monitoring.",
                "Document infrastructure cost controls and architecture diagram in README.",
            ),
            deliverable = "Live cloud deployment guide + reproducible CLI deployment scripts.",
        ),
        "Flutter" to SprintPlaybook(
            focus = "Cross-Platform UI Architecture with Flutter & Dart",
            tasks = listOf(
                "Build modular Material 3 Flutter screens with responsive layouts and immutable Dart models.",
                "Wire async REST API calls with typed deserialization, shimmer loaders, and offline retry banners.",
                "Add widget tests validating core user interactions across viewports.",
            ),
            deliverable = "3-screen Flutter prototype with passing widget tests and screenshots.",
        ),
        "Firebase" to SprintPlaybook(
            focus = "Firebase Auth, Firestore Security Rules & Realtime Sync",
            tasks = listOf(
                "Integrate Firebase Auth (Email + Google) and model user-scoped Firestore collections with strict rules.",
                "Implement offline persistence and optimistic UI updates for student records.",
                "Verify unauthorized cross-user reads are blocked via Firestore rule tests.",
            ),
            deliverable = "Rule-protected Firebase backend integration with Auth + Firestore sync.",
        ),
        "SQLite" to SprintPlaybook(
            focus = "Local Relational Persistence & Indexing with SQLite",
            tasks = listOf(
                "Design normalized SQLite tables with foreign keys, migrations, and composite indexes.",
                "Implement parameterized CRUD DAO helpers preventing SQL injection.",
                "Write automated persistence tests verifying schema migration safety.",
            ),
            deliverable = "Tested local SQLite repository layer with schema migration support.",
        ),
    )
}
