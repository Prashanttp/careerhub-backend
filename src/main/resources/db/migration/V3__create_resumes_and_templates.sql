CREATE TABLE templates (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    html_content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE resumes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    template_id BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resumes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_resumes_template FOREIGN KEY (template_id) REFERENCES templates(id)
);

CREATE TABLE resume_sections (
    id BIGSERIAL PRIMARY KEY,
    resume_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    content JSONB NOT NULL,
    display_order INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resume_sections_resume FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE
);

CREATE INDEX idx_resumes_user_id ON resumes(user_id);
CREATE INDEX idx_resume_sections_resume_id ON resume_sections(resume_id);

-- Seed templates
INSERT INTO templates (name, html_content) VALUES 
('Classic', 
'<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8"/>
    <title>Resume</title>
    <style>
        body { font-family: "Georgia", serif; margin: 40px; color: #333; line-height: 1.5; font-size: 11pt; }
        .header { text-align: center; margin-bottom: 25px; }
        .name { font-size: 26pt; font-weight: bold; margin: 0; text-transform: uppercase; color: #111; letter-spacing: 1px; }
        .contact { font-size: 10pt; margin-top: 8px; color: #555; font-family: "Helvetica Neue", Arial, sans-serif; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 13pt; font-weight: bold; text-transform: uppercase; border-bottom: 1.5px solid #222; padding-bottom: 2px; margin-bottom: 10px; color: #222; letter-spacing: 0.5px; }
        .profile-summary { font-size: 10.5pt; text-align: justify; }
        .item { margin-bottom: 12px; }
        .item-title-row { font-family: "Helvetica Neue", Arial, sans-serif; font-weight: bold; font-size: 11pt; }
        .item-subtitle-row { font-style: italic; color: #444; margin-top: 2px; font-size: 10pt; }
        .item-details { font-size: 10pt; color: #555; }
        .item-description { font-size: 10pt; margin-top: 5px; text-align: justify; }
        .bullet-list { margin: 5px 0 0 0; padding-left: 20px; }
        .bullet-item { font-size: 10pt; margin-bottom: 3px; }
        .skills-grid { font-size: 10pt; }
        .skills-category { font-weight: bold; margin-bottom: 4px; }
        .skills-list { color: #444; }
    </style>
</head>
<body>
    <div class="header">
        <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
        <div class="contact">
            <span th:text="${user.email}">john.doe@example.com</span>
        </div>
    </div>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null}">
        <div class="section-title">Professional Summary</div>
        <div class="profile-summary" th:text="${profileSection.content.summary}"></div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null}">
        <div class="section-title">Professional Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table style="width: 100%;">
                <tr class="item-title-row">
                    <td th:text="${exp.role}">Software Engineer</td>
                    <td style="text-align: right;" th:text="${exp.startDate + '' - '' + exp.endDate}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp.company + '' - '' + exp.location}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp.description != null}" th:text="${exp.description}"></div>
            <ul class="bullet-list" th:if="${exp.bullets != null}">
                <li class="bullet-item" th:each="bullet : ${exp.bullets}" th:text="${bullet}"></li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table style="width: 100%;">
                <tr class="item-title-row">
                    <td th:text="${edu.degree}">B.S. Computer Science</td>
                    <td style="text-align: right;" th:text="${edu.startDate + '' - '' + edu.endDate}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu.institution + '' - '' + edu.location}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu.gpa != null}" th:text="${''GPA: '' + edu.gpa}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table style="width: 100%;">
                <tr class="item-title-row">
                    <td th:text="${proj.name}">Project Name</td>
                    <td style="text-align: right;" th:if="${proj.date != null}" th:text="${proj.date}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj.technologies != null}" th:text="${''Technologies: '' + proj.technologies}">Java, Spring</div>
            <div class="item-description" th:text="${proj.description}">Project details.</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup.category + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup.skills, '', '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach.title}">Award</strong>
                <span th:if="${ach.date != null}" th:text="${'' ('' + ach.date + '')''}"> (2023)</span>
                <span th:text="${'' - '' + ach.description}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>'
),
('Modern', 
'<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8"/>
    <title>Resume</title>
    <style>
        body { font-family: "Helvetica Neue", Arial, sans-serif; margin: 30px; color: #2C3E50; line-height: 1.4; font-size: 10pt; }
        .header { background-color: #34495E; color: white; padding: 25px; margin: -30px -30px 25px -30px; border-bottom: 4px solid #1ABC9C; }
        .name { font-size: 24pt; font-weight: bold; margin: 0; text-transform: uppercase; letter-spacing: 1px; }
        .contact { font-size: 9.5pt; margin-top: 5px; opacity: 0.9; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 12pt; font-weight: bold; text-transform: uppercase; border-bottom: 2px solid #1ABC9C; padding-bottom: 3px; margin-bottom: 8px; color: #34495E; letter-spacing: 0.5px; }
        .profile-summary { font-size: 9.5pt; text-align: justify; color: #34495E; }
        .item { margin-bottom: 12px; }
        .item-title-row { font-weight: bold; font-size: 10.5pt; color: #2C3E50; }
        .item-subtitle-row { font-style: italic; color: #7F8C8D; margin-top: 1px; font-size: 9.5pt; }
        .item-details { font-size: 9.5pt; color: #7F8C8D; }
        .item-description { font-size: 9.5pt; margin-top: 4px; text-align: justify; color: #34495E; }
        .bullet-list { margin: 4px 0 0 0; padding-left: 18px; }
        .bullet-item { font-size: 9.5pt; margin-bottom: 2px; color: #34495E; }
        .skills-grid { font-size: 9.5pt; }
        .skills-category { font-weight: bold; color: #34495E; }
        .skills-list { color: #5D6D7E; }
    </style>
</head>
<body>
    <div class="header">
        <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
        <div class="contact">
            <span th:text="${user.email}">john.doe@example.com</span>
        </div>
    </div>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null}">
        <div class="section-title">Summary</div>
        <div class="profile-summary" th:text="${profileSection.content.summary}"></div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null}">
        <div class="section-title">Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table style="width: 100%;">
                <tr class="item-title-row">
                    <td th:text="${exp.role}">Software Engineer</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${exp.startDate + '' - '' + exp.endDate}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp.company + '' - '' + exp.location}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp.description != null}" th:text="${exp.description}"></div>
            <ul class="bullet-list" th:if="${exp.bullets != null}">
                <li class="bullet-item" th:each="bullet : ${exp.bullets}" th:text="${bullet}"></li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table style="width: 100%;">
                <tr class="item-title-row">
                    <td th:text="${edu.degree}">B.S. Computer Science</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${edu.startDate + '' - '' + edu.endDate}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu.institution + '' - '' + edu.location}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu.gpa != null}" th:text="${''GPA: '' + edu.gpa}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table style="width: 100%;">
                <tr class="item-title-row">
                    <td th:text="${proj.name}">Project Name</td>
                    <td style="text-align: right; color: #1ABC9C;" th:if="${proj.date != null}" th:text="${proj.date}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj.technologies != null}" th:text="${''Technologies: '' + proj.technologies}">Java, Spring</div>
            <div class="item-description" th:text="${proj.description}">Project details.</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup.category + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup.skills, '', '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach.title}">Award</strong>
                <span th:if="${ach.date != null}" th:text="${'' ('' + ach.date + '')''}"> (2023)</span>
                <span th:text="${'' - '' + ach.description}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>'
);
