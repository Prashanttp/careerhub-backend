CREATE TABLE jobs (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    company VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT NOT NULL,
    skills JSONB NOT NULL,
    salary VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_jobs_title ON jobs(title);
CREATE INDEX idx_jobs_company ON jobs(company);

-- Seed 18 sample jobs
INSERT INTO jobs (title, company, location, description, requirements, skills, salary) VALUES
('Backend Engineer (Spring Boot)', 'CareerHub AI', 'New York, NY', 
 'We are looking for a Backend Engineer to build scalable APIs and AI integrations for our career portal.',
 '3+ years experience with Java, Spring Boot, REST APIs, and relational databases.',
 '["Java", "Spring Boot", "PostgreSQL", "REST API", "Git", "Maven"]',
 '$110,000 - $140,000'),

('Senior Java Developer', 'Netflix', 'Los Gatos, CA (Hybrid)',
 'Join the platform team at Netflix to build core streaming infrastructures and high-throughput microservices.',
 '5+ years experience with Java, Spring Boot, microservice architectures, and system design.',
 '["Java", "Spring Boot", "Microservices", "System Design", "AWS", "NoSQL"]',
 '$180,000 - $250,000'),

('Full Stack Software Engineer', 'Meta', 'Menlo Park, CA',
 'Work on building frontend and backend interfaces for Meta family of apps, connecting billions of users.',
 'Strong coding proficiency in React/TypeScript and Java/Python backend systems.',
 '["React", "TypeScript", "Java", "Python", "GraphQL", "System Design"]',
 '$160,000 - $220,000'),

('DevOps Cloud Engineer', 'Microsoft', 'Redmond, WA',
 'Manage deployments, infrastructure as code, and continuous delivery pipelines across Azure clouds.',
 'Experience with Docker, Kubernetes, CI/CD pipelines, and Azure/AWS cloud scripting.',
 '["Docker", "Kubernetes", "Azure", "CI/CD", "Terraform", "Shell scripting"]',
 '$130,000 - $170,000'),

('Data Engineer', 'Uber', 'San Francisco, CA',
 'Design, build, and maintain data pipelines that process millions of trips per day globally.',
 'Hands-on experience with Spark, Hadoop, SQL, Python, and data warehousing systems.',
 '["Python", "SQL", "Apache Spark", "Hadoop", "Data Pipelines", "Snowflake"]',
 '$140,000 - $190,000'),

('Machine Learning Engineer', 'OpenAI', 'San Francisco, CA',
 'Develop and refine state of the art generative AI systems, fine-tuning large language models.',
 'Deep knowledge of deep learning frameworks, Python, PyTorch, and NLP.',
 '["Python", "PyTorch", "Generative AI", "NLP", "Machine Learning", "Transformers"]',
 '$200,000 - $300,000'),

('Security Engineer', 'CrowdStrike', 'Austin, TX',
 'Secure corporate environments, analyze threats, and build automated security tools.',
 'Expertise in network security, system hardening, and programming in Python/Go.',
 '["Python", "Go", "Network Security", "IAM", "Threat Modeling", "Linux"]',
 '$120,000 - $160,000'),

('QA Automation Engineer', 'Apple', 'Cupertino, CA',
 'Create automation scripts and quality frameworks to certify macOS and iOS components.',
 'Solid knowledge of test automation frameworks, Selenium, Java, and Python.',
 '["Java", "Selenium", "Python", "JUnit", "QA Testing", "CI/CD"]',
 '$115,000 - $150,000'),

('Frontend Architect', 'Vercel', 'Remote',
 'Help build Next.js framework and serverless deployment dashboards for frontend developers globally.',
 'Deep understanding of React, Next.js, web performance, and developer tools.',
 '["React", "Next.js", "TypeScript", "HTML5", "CSS3", "Web Performance"]',
 '$150,000 - $210,000'),

('Cloud Security Architect', 'Palo Alto Networks', 'Santa Clara, CA',
 'Define secure cloud reference architectures and engineer security controls for cloud platforms.',
 'Experience in cloud security postures, AWS/GCP, and compliance auditing.',
 '["AWS", "GCP", "Cloud Security", "Terraform", "IAM", "Compliance"]',
 '$170,000 - $230,000'),

('Database Administrator (DBA)', 'Oracle', 'Austin, TX',
 'Maintain database reliability, optimize performance, and oversee backups and migration strategies.',
 'Strong SQL skills, Oracle DB management, recovery strategies, and shell scripting.',
 '["Oracle DB", "SQL", "Database Administration", "Backup & Recovery", "Linux"]',
 '$110,000 - $150,000'),

('Site Reliability Engineer', 'Twitter/X', 'San Francisco, CA',
 'Ensure uptime, performance, and latency requirements are met for real-time messaging engines.',
 'Proficient in Linux administration, scripting, prometheus monitoring, and containerization.',
 '["Linux", "Kubernetes", "Prometheus", "Python", "Go", "Docker"]',
 '$130,000 - $185,000'),

('Junior Java Developer', 'Infosys', 'Dallas, TX',
 'Beginner/entry-level Java role supporting client enterprise application management.',
 'Degree in Computer Science or similar. Familiarity with Java syntax and database basics.',
 '["Java", "SQL", "Git", "OOP", "HTML", "CSS"]',
 '$65,000 - $85,000'),

('Java Backend Consultant', 'Capgemini', 'Chicago, IL',
 'Deliver technical consulting services to enterprise clients migrating to modern Java stacks.',
 'Experience with Java EE or Spring Boot and cloud database migrations.',
 '["Java", "Spring Boot", "REST API", "SQL", "AWS", "Hibernate"]',
 '$95,000 - $130,000'),

('Senior Product Manager', 'Stripe', 'Seattle, WA',
 'Lead product strategy for developers building cross-border payment platforms.',
 'Experience managing developer APIs, SaaS products, and writing technical specs.',
 '["Product Management", "SaaS", "APIs", "Data Analytics", "Agile"]',
 '$160,000 - $220,000'),

('Rust Core Engineer', 'Cloudflare', 'Austin, TX',
 'Develop network routing and proxy logic at the edge using Rust for high performance.',
 'Deep knowledge of systems programming in Rust, C++, concurrency, and networking.',
 '["Rust", "C++", "Networking", "Concurrency", "Linux", "WebAssembly"]',
 '$170,000 - $240,000'),

('Android Developer', 'Spotify', 'New York, NY',
 'Build dynamic mobile experiences for Spotify Android client supporting offline playback and UI.',
 'Expertise in Kotlin, Android SDK, and modern architecture patterns (MVVM).',
 '["Kotlin", "Android SDK", "MVVM", "Git", "REST API", "Jetpack Compose"]',
 '$130,000 - $175,000'),

('React Native Engineer', 'Airbnb', 'Remote',
 'Develop high-performance cross-platform features for Airbnb guest experience.',
 'Highly skilled with React Native, React, JavaScript, and mobile app profiling.',
 '["React Native", "React", "JavaScript", "TypeScript", "Mobile Development", "Redux"]',
 '$140,000 - $190,000');
