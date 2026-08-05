-- Update legacy templates (id=1, id=2) and photo/no-photo template variants to strict, well-formed XHTML using CSS 2.1 table layouts

-- Update 'Classic' (id=1)
UPDATE templates SET html_content = '<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Resume</title>
    <style type="text/css">
        body { font-family: "Georgia", serif; margin: 40px; color: #333; line-height: 1.5; font-size: 11pt; }
        .header { text-align: center; border-bottom: 2px solid #222; padding-bottom: 10px; margin-bottom: 20px; }
        .name { font-size: 26pt; font-weight: bold; margin: 0; text-transform: uppercase; color: #111; letter-spacing: 1px; }
        .title { font-size: 14pt; font-style: italic; color: #555; margin-top: 5px; }
        .contact { font-size: 10pt; margin-top: 8px; color: #555; font-family: "Helvetica Neue", Arial, sans-serif; }
        .contact-item { margin-right: 10px; }
        .links { font-size: 9.5pt; margin-top: 5px; font-family: "Helvetica Neue", Arial, sans-serif; }
        .links a { color: #333; text-decoration: none; margin-right: 10px; border-bottom: 1px solid #777; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 13pt; font-weight: bold; text-transform: uppercase; border-bottom: 1.5px solid #222; padding-bottom: 2px; margin-bottom: 10px; color: #222; letter-spacing: 0.5px; }
        .profile-summary { font-size: 10.5pt; text-align: justify; }
        .item { margin-bottom: 12px; }
        .item-title-table { width: 100%; }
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
        <div th:if="${personalInfoSection != null and personalInfoSection.content != null}">
            <div class="name" th:text="${personalInfoSection.content[''fullName'']}">John Doe</div>
            <div class="title" th:if="${personalInfoSection.content[''title''] != null and personalInfoSection.content[''title''] != ''''}" th:text="${personalInfoSection.content[''title'']}">Software Engineer</div>
            <div class="contact">
                <span class="contact-item" th:text="${personalInfoSection.content[''email'']}">john.doe@example.com</span>
                <span class="contact-item" th:if="${personalInfoSection.content[''location''] != null and personalInfoSection.content[''location''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''location'']}">| San Francisco, CA</span>
            </div>
            <div class="links">
                <a th:if="${personalInfoSection.content[''linkedinUrl''] != null and personalInfoSection.content[''linkedinUrl''] != ''''}" th:href="${personalInfoSection.content[''linkedinUrl'']}">LinkedIn</a>
                <a th:if="${personalInfoSection.content[''githubUrl''] != null and personalInfoSection.content[''githubUrl''] != ''''}" th:href="${personalInfoSection.content[''githubUrl'']}">GitHub</a>
                <a th:if="${personalInfoSection.content[''portfolioUrl''] != null and personalInfoSection.content[''portfolioUrl''] != ''''}" th:href="${personalInfoSection.content[''portfolioUrl'']}">Portfolio</a>
                <a th:if="${personalInfoSection.content[''leetcodeUrl''] != null and personalInfoSection.content[''leetcodeUrl''] != ''''}" th:href="${personalInfoSection.content[''leetcodeUrl'']}">LeetCode</a>
            </div>
        </div>
        <div th:if="${personalInfoSection == null or personalInfoSection.content == null}">
            <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
            <div class="contact">
                <span class="contact-item" th:text="${user.email}">john.doe@example.com</span>
            </div>
        </div>
    </div>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null and profileSection.content != null}">
        <div class="section-title">Professional Summary</div>
        <div class="profile-summary" th:text="${profileSection.content[''summary'']}">Summary text</div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null and experienceSection.content != null}">
        <div class="section-title">Professional Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${exp[''role'']}">Software Engineer</td>
                    <td style="text-align: right;" th:text="${exp[''startDate''] + '' - '' + exp[''endDate'']}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp[''company''] + '' - '' + exp[''location'']}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp[''description''] != null}" th:text="${exp[''description'']}">Description</div>
            <ul class="bullet-list" th:if="${exp[''bullets''] != null}">
                <li class="bullet-item" th:each="bullet : ${exp[''bullets'']}" th:text="${bullet}">Bullet point</li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null and educationSection.content != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${edu[''degree'']}">B.S. Computer Science</td>
                    <td style="text-align: right;" th:text="${edu[''startDate''] + '' - '' + edu[''endDate'']}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu[''institution''] + '' - '' + edu[''location'']}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu[''gpa''] != null}" th:text="${''GPA: '' + edu[''gpa'']}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null and projectsSection.content != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td>
                        <span th:text="${proj[''name'']}">Project Name</span>
                        <span th:if="${proj[''link''] != null and proj[''link''] != ''''}" style="font-weight: normal; font-size: 9.5pt;">
                            (<a th:href="${proj[''link'']}" th:text="${proj[''link'']}">Link</a>)
                        </span>
                    </td>
                    <td style="text-align: right;" th:if="${proj[''date''] != null}" th:text="${proj[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj[''technologies''] != null}" th:text="${''Technologies: '' + proj[''technologies'']}">Java, Spring</div>
            <div class="item-description" th:if="${proj[''description''] != null}" th:text="${proj[''description'']}">Project details.</div>
        </div>
    </div>

    <!-- CERTIFICATIONS SECTION -->
    <div class="section" th:if="${certificationsSection != null and certificationsSection.content != null}">
        <div class="section-title">Certifications</div>
        <div class="item" th:each="cert : ${certificationsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${cert[''name'']}">AWS Certified Solutions Architect</td>
                    <td style="text-align: right;" th:if="${cert[''date''] != null}" th:text="${cert[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${cert[''issuer'']}">Amazon Web Services</div>
            <div class="item-description" th:if="${cert[''description''] != null and cert[''description''] != ''''}" th:text="${cert[''description'']}">Description</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null and skillsSection.content != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup[''category''] + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup[''skills''], '' , '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null and achievementsSection.content != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach[''title'']}">Award</strong>
                <span th:if="${ach[''date''] != null}" th:text="${'' ('' + ach[''date''] + '')''}"> (2023)</span>
                <span th:if="${ach[''description''] != null}" th:text="${'' - '' + ach[''description'']}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>' WHERE id = 1;

-- Update 'Modern' (id=2)
UPDATE templates SET html_content = '<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Resume</title>
    <style type="text/css">
        body { font-family: "Helvetica Neue", Arial, sans-serif; margin: 30px; color: #2C3E50; line-height: 1.4; font-size: 10pt; }
        .header { background-color: #34495E; color: white; padding: 25px; margin-bottom: 25px; border-bottom: 4px solid #1ABC9C; }
        .name { font-size: 24pt; font-weight: bold; margin: 0; text-transform: uppercase; letter-spacing: 1px; }
        .title { font-size: 13pt; color: #1ABC9C; margin-top: 3px; font-weight: bold; }
        .contact { font-size: 9.5pt; margin-top: 8px; opacity: 0.9; }
        .contact-item { margin-right: 10px; }
        .links { font-size: 9pt; margin-top: 5px; }
        .links a { color: #1ABC9C; text-decoration: none; margin-right: 10px; font-weight: bold; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 12pt; font-weight: bold; text-transform: uppercase; border-bottom: 2px solid #1ABC9C; padding-bottom: 3px; margin-bottom: 8px; color: #34495E; letter-spacing: 0.5px; }
        .profile-summary { font-size: 9.5pt; text-align: justify; color: #34495E; }
        .item { margin-bottom: 12px; }
        .item-title-table { width: 100%; }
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
        <div th:if="${personalInfoSection != null and personalInfoSection.content != null}">
            <div class="name" th:text="${personalInfoSection.content[''fullName'']}">John Doe</div>
            <div class="title" th:if="${personalInfoSection.content[''title''] != null and personalInfoSection.content[''title''] != ''''}" th:text="${personalInfoSection.content[''title'']}">Software Engineer</div>
            <div class="contact">
                <span class="contact-item" th:text="${personalInfoSection.content[''email'']}">john.doe@example.com</span>
                <span class="contact-item" th:if="${personalInfoSection.content[''location''] != null and personalInfoSection.content[''location''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''location'']}">| San Francisco, CA</span>
            </div>
            <div class="links">
                <a th:if="${personalInfoSection.content[''linkedinUrl''] != null and personalInfoSection.content[''linkedinUrl''] != ''''}" th:href="${personalInfoSection.content[''linkedinUrl'']}">LinkedIn</a>
                <a th:if="${personalInfoSection.content[''githubUrl''] != null and personalInfoSection.content[''githubUrl''] != ''''}" th:href="${personalInfoSection.content[''githubUrl'']}">GitHub</a>
                <a th:if="${personalInfoSection.content[''portfolioUrl''] != null and personalInfoSection.content[''portfolioUrl''] != ''''}" th:href="${personalInfoSection.content[''portfolioUrl'']}">Portfolio</a>
                <a th:if="${personalInfoSection.content[''leetcodeUrl''] != null and personalInfoSection.content[''leetcodeUrl''] != ''''}" th:href="${personalInfoSection.content[''leetcodeUrl'']}">LeetCode</a>
            </div>
        </div>
        <div th:if="${personalInfoSection == null or personalInfoSection.content == null}">
            <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
            <div class="contact">
                <span class="contact-item" th:text="${user.email}">john.doe@example.com</span>
            </div>
        </div>
    </div>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null and profileSection.content != null}">
        <div class="section-title">Summary</div>
        <div class="profile-summary" th:text="${profileSection.content[''summary'']}">Summary text</div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null and experienceSection.content != null}">
        <div class="section-title">Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${exp[''role'']}">Software Engineer</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${exp[''startDate''] + '' - '' + exp[''endDate'']}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp[''company''] + '' - '' + exp[''location'']}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp[''description''] != null}" th:text="${exp[''description'']}">Description</div>
            <ul class="bullet-list" th:if="${exp[''bullets''] != null}">
                <li class="bullet-item" th:each="bullet : ${exp[''bullets'']}" th:text="${bullet}">Bullet point</li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null and educationSection.content != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${edu[''degree'']}">B.S. Computer Science</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${edu[''startDate''] + '' - '' + edu[''endDate'']}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu[''institution''] + '' - '' + edu[''location'']}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu[''gpa''] != null}" th:text="${''GPA: '' + edu[''gpa'']}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null and projectsSection.content != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td>
                        <span th:text="${proj[''name'']}">Project Name</span>
                        <span th:if="${proj[''link''] != null and proj[''link''] != ''''}" style="font-weight: normal; font-size: 9.5pt;">
                            (<a th:href="${proj[''link'']}" th:text="${proj[''link'']}">Link</a>)
                        </span>
                    </td>
                    <td style="text-align: right; color: #1ABC9C;" th:if="${proj[''date''] != null}" th:text="${proj[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj[''technologies''] != null}" th:text="${''Technologies: '' + proj[''technologies'']}">Java, Spring</div>
            <div class="item-description" th:if="${proj[''description''] != null}" th:text="${proj[''description'']}">Project details.</div>
        </div>
    </div>

    <!-- CERTIFICATIONS SECTION -->
    <div class="section" th:if="${certificationsSection != null and certificationsSection.content != null}">
        <div class="section-title">Certifications</div>
        <div class="item" th:each="cert : ${certificationsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${cert[''name'']}">AWS Certified Solutions Architect</td>
                    <td style="text-align: right; color: #1ABC9C;" th:if="${cert[''date''] != null}" th:text="${cert[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${cert[''issuer'']}">Amazon Web Services</div>
            <div class="item-description" th:if="${cert[''description''] != null and cert[''description''] != ''''}" th:text="${cert[''description'']}">Description</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null and skillsSection.content != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup[''category''] + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup[''skills''], '' , '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null and achievementsSection.content != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach[''title'']}">Award</strong>
                <span th:if="${ach[''date''] != null}" th:text="${'' ('' + ach[''date''] + '')''}"> (2023)</span>
                <span th:if="${ach[''description''] != null}" th:text="${'' - '' + ach[''description'']}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>' WHERE id = 2;

-- Update 'Classic-Photo'
UPDATE templates SET html_content = '<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Resume</title>
    <style type="text/css">
        body { font-family: "Georgia", serif; margin: 40px; color: #333; line-height: 1.5; font-size: 11pt; }
        .header-table { width: 100%; border-bottom: 2px solid #222; padding-bottom: 10px; margin-bottom: 20px; }
        .name { font-size: 26pt; font-weight: bold; margin: 0; text-transform: uppercase; color: #111; letter-spacing: 1px; }
        .title { font-size: 14pt; font-style: italic; color: #555; margin-top: 5px; }
        .contact { font-size: 10pt; margin-top: 8px; color: #555; font-family: "Helvetica Neue", Arial, sans-serif; }
        .contact-item { margin-right: 10px; }
        .links { font-size: 9.5pt; margin-top: 5px; font-family: "Helvetica Neue", Arial, sans-serif; }
        .links a { color: #333; text-decoration: none; margin-right: 10px; border-bottom: 1px solid #777; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 13pt; font-weight: bold; text-transform: uppercase; border-bottom: 1.5px solid #222; padding-bottom: 2px; margin-bottom: 10px; color: #222; letter-spacing: 0.5px; }
        .profile-summary { font-size: 10.5pt; text-align: justify; }
        .item { margin-bottom: 12px; }
        .item-title-table { width: 100%; }
        .item-title-row { font-family: "Helvetica Neue", Arial, sans-serif; font-weight: bold; font-size: 11pt; }
        .item-subtitle-row { font-style: italic; color: #444; margin-top: 2px; font-size: 10pt; }
        .item-details { font-size: 10pt; color: #555; }
        .item-description { font-size: 10pt; margin-top: 5px; text-align: justify; }
        .bullet-list { margin: 5px 0 0 0; padding-left: 20px; }
        .bullet-item { font-size: 10pt; margin-bottom: 3px; }
        .skills-grid { font-size: 10pt; }
        .skills-category { font-weight: bold; margin-bottom: 4px; }
        .skills-list { color: #444; }
        .photo-img { width: 100px; height: 100px; border: 1px solid #222; }
    </style>
</head>
<body>
    <table class="header-table">
        <tr>
            <td style="vertical-align: top;">
                <div th:if="${personalInfoSection != null and personalInfoSection.content != null}">
                    <div class="name" th:text="${personalInfoSection.content[''fullName'']}">John Doe</div>
                    <div class="title" th:if="${personalInfoSection.content[''title''] != null and personalInfoSection.content[''title''] != ''''}" th:text="${personalInfoSection.content[''title'']}">Software Engineer</div>
                    <div class="contact">
                        <span class="contact-item" th:text="${personalInfoSection.content[''email'']}">john.doe@example.com</span>
                        <span class="contact-item" th:if="${personalInfoSection.content[''phone''] != null and personalInfoSection.content[''phone''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''phone'']}">| 123-456-7890</span>
                        <span class="contact-item" th:if="${personalInfoSection.content[''location''] != null and personalInfoSection.content[''location''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''location'']}">| San Francisco, CA</span>
                    </div>
                    <div class="links">
                        <a th:if="${personalInfoSection.content[''linkedinUrl''] != null and personalInfoSection.content[''linkedinUrl''] != ''''}" th:href="${personalInfoSection.content[''linkedinUrl'']}">LinkedIn</a>
                        <a th:if="${personalInfoSection.content[''githubUrl''] != null and personalInfoSection.content[''githubUrl''] != ''''}" th:href="${personalInfoSection.content[''githubUrl'']}">GitHub</a>
                        <a th:if="${personalInfoSection.content[''portfolioUrl''] != null and personalInfoSection.content[''portfolioUrl''] != ''''}" th:href="${personalInfoSection.content[''portfolioUrl'']}">Portfolio</a>
                        <a th:if="${personalInfoSection.content[''leetcodeUrl''] != null and personalInfoSection.content[''leetcodeUrl''] != ''''}" th:href="${personalInfoSection.content[''leetcodeUrl'']}">LeetCode</a>
                    </div>
                </div>
                <div th:if="${personalInfoSection == null or personalInfoSection.content == null}">
                    <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
                    <div class="contact">
                        <span class="contact-item" th:text="${user.email}">john.doe@example.com</span>
                    </div>
                </div>
            </td>
            <td style="width: 110px; text-align: right; vertical-align: top;" th:if="${photoBase64 != null}">
                <img class="photo-img" th:src="${photoBase64}" alt="Photo" />
            </td>
        </tr>
    </table>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null and profileSection.content != null}">
        <div class="section-title">Professional Summary</div>
        <div class="profile-summary" th:text="${profileSection.content[''summary'']}">Summary text</div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null and experienceSection.content != null}">
        <div class="section-title">Professional Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${exp[''role'']}">Software Engineer</td>
                    <td style="text-align: right;" th:text="${exp[''startDate''] + '' - '' + exp[''endDate'']}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp[''company''] + '' - '' + exp[''location'']}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp[''description''] != null}" th:text="${exp[''description'']}">Description</div>
            <ul class="bullet-list" th:if="${exp[''bullets''] != null}">
                <li class="bullet-item" th:each="bullet : ${exp[''bullets'']}" th:text="${bullet}">Bullet point</li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null and educationSection.content != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${edu[''degree'']}">B.S. Computer Science</td>
                    <td style="text-align: right;" th:text="${edu[''startDate''] + '' - '' + edu[''endDate'']}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu[''institution''] + '' - '' + edu[''location'']}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu[''gpa''] != null}" th:text="${''GPA: '' + edu[''gpa'']}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null and projectsSection.content != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td>
                        <span th:text="${proj[''name'']}">Project Name</span>
                        <span th:if="${proj[''link''] != null and proj[''link''] != ''''}" style="font-weight: normal; font-size: 9.5pt;">
                            (<a th:href="${proj[''link'']}" th:text="${proj[''link'']}">Link</a>)
                        </span>
                    </td>
                    <td style="text-align: right;" th:if="${proj[''date''] != null}" th:text="${proj[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj[''technologies''] != null}" th:text="${''Technologies: '' + proj[''technologies'']}">Java, Spring</div>
            <div class="item-description" th:if="${proj[''description''] != null}" th:text="${proj[''description'']}">Project details.</div>
        </div>
    </div>

    <!-- CERTIFICATIONS SECTION -->
    <div class="section" th:if="${certificationsSection != null and certificationsSection.content != null}">
        <div class="section-title">Certifications</div>
        <div class="item" th:each="cert : ${certificationsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${cert[''name'']}">AWS Certified Solutions Architect</td>
                    <td style="text-align: right;" th:if="${cert[''date''] != null}" th:text="${cert[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${cert[''issuer'']}">Amazon Web Services</div>
            <div class="item-description" th:if="${cert[''description''] != null and cert[''description''] != ''''}" th:text="${cert[''description'']}">Description</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null and skillsSection.content != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup[''category''] + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup[''skills''], '' , '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null and achievementsSection.content != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach[''title'']}">Award</strong>
                <span th:if="${ach[''date''] != null}" th:text="${'' ('' + ach[''date''] + '')''}"> (2023)</span>
                <span th:if="${ach[''description''] != null}" th:text="${'' - '' + ach[''description'']}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>' WHERE name = 'Classic-Photo';

-- Update 'Classic-NoPhoto'
UPDATE templates SET html_content = '<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Resume</title>
    <style type="text/css">
        body { font-family: "Georgia", serif; margin: 40px; color: #333; line-height: 1.5; font-size: 11pt; }
        .header { text-align: center; border-bottom: 2px solid #222; padding-bottom: 10px; margin-bottom: 20px; }
        .name { font-size: 26pt; font-weight: bold; margin: 0; text-transform: uppercase; color: #111; letter-spacing: 1px; }
        .title { font-size: 14pt; font-style: italic; color: #555; margin-top: 5px; }
        .contact { font-size: 10pt; margin-top: 8px; color: #555; font-family: "Helvetica Neue", Arial, sans-serif; }
        .contact-item { margin-right: 10px; }
        .links { font-size: 9.5pt; margin-top: 5px; font-family: "Helvetica Neue", Arial, sans-serif; }
        .links a { color: #333; text-decoration: none; margin-right: 10px; border-bottom: 1px solid #777; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 13pt; font-weight: bold; text-transform: uppercase; border-bottom: 1.5px solid #222; padding-bottom: 2px; margin-bottom: 10px; color: #222; letter-spacing: 0.5px; }
        .profile-summary { font-size: 10.5pt; text-align: justify; }
        .item { margin-bottom: 12px; }
        .item-title-table { width: 100%; }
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
        <div th:if="${personalInfoSection != null and personalInfoSection.content != null}">
            <div class="name" th:text="${personalInfoSection.content[''fullName'']}">John Doe</div>
            <div class="title" th:if="${personalInfoSection.content[''title''] != null and personalInfoSection.content[''title''] != ''''}" th:text="${personalInfoSection.content[''title'']}">Software Engineer</div>
            <div class="contact">
                <span class="contact-item" th:text="${personalInfoSection.content[''email'']}">john.doe@example.com</span>
                <span class="contact-item" th:if="${personalInfoSection.content[''location''] != null and personalInfoSection.content[''location''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''location'']}">| San Francisco, CA</span>
            </div>
            <div class="links">
                <a th:if="${personalInfoSection.content[''linkedinUrl''] != null and personalInfoSection.content[''linkedinUrl''] != ''''}" th:href="${personalInfoSection.content[''linkedinUrl'']}">LinkedIn</a>
                <a th:if="${personalInfoSection.content[''githubUrl''] != null and personalInfoSection.content[''githubUrl''] != ''''}" th:href="${personalInfoSection.content[''githubUrl'']}">GitHub</a>
                <a th:if="${personalInfoSection.content[''portfolioUrl''] != null and personalInfoSection.content[''portfolioUrl''] != ''''}" th:href="${personalInfoSection.content[''portfolioUrl'']}">Portfolio</a>
                <a th:if="${personalInfoSection.content[''leetcodeUrl''] != null and personalInfoSection.content[''leetcodeUrl''] != ''''}" th:href="${personalInfoSection.content[''leetcodeUrl'']}">LeetCode</a>
            </div>
        </div>
        <div th:if="${personalInfoSection == null or personalInfoSection.content == null}">
            <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
            <div class="contact">
                <span class="contact-item" th:text="${user.email}">john.doe@example.com</span>
            </div>
        </div>
    </div>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null and profileSection.content != null}">
        <div class="section-title">Professional Summary</div>
        <div class="profile-summary" th:text="${profileSection.content[''summary'']}">Summary text</div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null and experienceSection.content != null}">
        <div class="section-title">Professional Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${exp[''role'']}">Software Engineer</td>
                    <td style="text-align: right;" th:text="${exp[''startDate''] + '' - '' + exp[''endDate'']}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp[''company''] + '' - '' + exp[''location'']}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp[''description''] != null}" th:text="${exp[''description'']}">Description</div>
            <ul class="bullet-list" th:if="${exp[''bullets''] != null}">
                <li class="bullet-item" th:each="bullet : ${exp[''bullets'']}" th:text="${bullet}">Bullet point</li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null and educationSection.content != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${edu[''degree'']}">B.S. Computer Science</td>
                    <td style="text-align: right;" th:text="${edu[''startDate''] + '' - '' + edu[''endDate'']}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu[''institution''] + '' - '' + edu[''location'']}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu[''gpa''] != null}" th:text="${''GPA: '' + edu[''gpa'']}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null and projectsSection.content != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td>
                        <span th:text="${proj[''name'']}">Project Name</span>
                        <span th:if="${proj[''link''] != null and proj[''link''] != ''''}" style="font-weight: normal; font-size: 9.5pt;">
                            (<a th:href="${proj[''link'']}" th:text="${proj[''link'']}">Link</a>)
                        </span>
                    </td>
                    <td style="text-align: right;" th:if="${proj[''date''] != null}" th:text="${proj[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj[''technologies''] != null}" th:text="${''Technologies: '' + proj[''technologies'']}">Java, Spring</div>
            <div class="item-description" th:if="${proj[''description''] != null}" th:text="${proj[''description'']}">Project details.</div>
        </div>
    </div>

    <!-- CERTIFICATIONS SECTION -->
    <div class="section" th:if="${certificationsSection != null and certificationsSection.content != null}">
        <div class="section-title">Certifications</div>
        <div class="item" th:each="cert : ${certificationsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${cert[''name'']}">AWS Certified Solutions Architect</td>
                    <td style="text-align: right;" th:if="${cert[''date''] != null}" th:text="${cert[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${cert[''issuer'']}">Amazon Web Services</div>
            <div class="item-description" th:if="${cert[''description''] != null and cert[''description''] != ''''}" th:text="${cert[''description'']}">Description</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null and skillsSection.content != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup[''category''] + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup[''skills''], '' , '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null and achievementsSection.content != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach[''title'']}">Award</strong>
                <span th:if="${ach[''date''] != null}" th:text="${'' ('' + ach[''date''] + '')''}"> (2023)</span>
                <span th:if="${ach[''description''] != null}" th:text="${'' - '' + ach[''description'']}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>' WHERE name = 'Classic-NoPhoto';

-- Update 'Modern-Photo'
UPDATE templates SET html_content = '<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Resume</title>
    <style type="text/css">
        body { font-family: "Helvetica Neue", Arial, sans-serif; margin: 30px; color: #2C3E50; line-height: 1.4; font-size: 10pt; }
        .header-table { width: 100%; background-color: #34495E; color: white; margin-bottom: 25px; border-bottom: 4px solid #1ABC9C; }
        .header-cell { padding: 25px; }
        .name { font-size: 24pt; font-weight: bold; margin: 0; text-transform: uppercase; letter-spacing: 1px; }
        .title { font-size: 13pt; color: #1ABC9C; margin-top: 3px; font-weight: bold; }
        .contact { font-size: 9.5pt; margin-top: 8px; opacity: 0.9; }
        .contact-item { margin-right: 10px; }
        .links { font-size: 9pt; margin-top: 5px; }
        .links a { color: #1ABC9C; text-decoration: none; margin-right: 10px; font-weight: bold; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 12pt; font-weight: bold; text-transform: uppercase; border-bottom: 2px solid #1ABC9C; padding-bottom: 3px; margin-bottom: 8px; color: #34495E; letter-spacing: 0.5px; }
        .profile-summary { font-size: 9.5pt; text-align: justify; color: #34495E; }
        .item { margin-bottom: 12px; }
        .item-title-table { width: 100%; }
        .item-title-row { font-weight: bold; font-size: 10.5pt; color: #2C3E50; }
        .item-subtitle-row { font-style: italic; color: #7F8C8D; margin-top: 1px; font-size: 9.5pt; }
        .item-details { font-size: 9.5pt; color: #7F8C8D; }
        .item-description { font-size: 9.5pt; margin-top: 4px; text-align: justify; color: #34495E; }
        .bullet-list { margin: 4px 0 0 0; padding-left: 18px; }
        .bullet-item { font-size: 9.5pt; margin-bottom: 2px; color: #34495E; }
        .skills-grid { font-size: 9.5pt; }
        .skills-category { font-weight: bold; color: #34495E; }
        .skills-list { color: #5D6D7E; }
        .photo-img { width: 90px; height: 90px; border: 2px solid #1ABC9C; }
    </style>
</head>
<body>
    <table class="header-table">
        <tr>
            <td class="header-cell" style="vertical-align: middle;">
                <div th:if="${personalInfoSection != null and personalInfoSection.content != null}">
                    <div class="name" th:text="${personalInfoSection.content[''fullName'']}">John Doe</div>
                    <div class="title" th:if="${personalInfoSection.content[''title''] != null and personalInfoSection.content[''title''] != ''''}" th:text="${personalInfoSection.content[''title'']}">Software Engineer</div>
                    <div class="contact">
                        <span class="contact-item" th:text="${personalInfoSection.content[''email'']}">john.doe@example.com</span>
                        <span class="contact-item" th:if="${personalInfoSection.content[''phone''] != null and personalInfoSection.content[''phone''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''phone'']}">| 123-456-7890</span>
                        <span class="contact-item" th:if="${personalInfoSection.content[''location''] != null and personalInfoSection.content[''location''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''location'']}">| San Francisco, CA</span>
                    </div>
                    <div class="links">
                        <a th:if="${personalInfoSection.content[''linkedinUrl''] != null and personalInfoSection.content[''linkedinUrl''] != ''''}" th:href="${personalInfoSection.content[''linkedinUrl'']}">LinkedIn</a>
                        <a th:if="${personalInfoSection.content[''githubUrl''] != null and personalInfoSection.content[''githubUrl''] != ''''}" th:href="${personalInfoSection.content[''githubUrl'']}">GitHub</a>
                        <a th:if="${personalInfoSection.content[''portfolioUrl''] != null and personalInfoSection.content[''portfolioUrl''] != ''''}" th:href="${personalInfoSection.content[''portfolioUrl'']}">Portfolio</a>
                        <a th:if="${personalInfoSection.content[''leetcodeUrl''] != null and personalInfoSection.content[''leetcodeUrl''] != ''''}" th:href="${personalInfoSection.content[''leetcodeUrl'']}">LeetCode</a>
                    </div>
                </div>
                <div th:if="${personalInfoSection == null or personalInfoSection.content == null}">
                    <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
                    <div class="contact">
                        <span class="contact-item" th:text="${user.email}">john.doe@example.com</span>
                    </div>
                </div>
            </td>
            <td class="header-cell" style="width: 100px; text-align: right; vertical-align: middle;" th:if="${photoBase64 != null}">
                <img class="photo-img" th:src="${photoBase64}" alt="Photo" />
            </td>
        </tr>
    </table>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null and profileSection.content != null}">
        <div class="section-title">Summary</div>
        <div class="profile-summary" th:text="${profileSection.content[''summary'']}">Summary text</div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null and experienceSection.content != null}">
        <div class="section-title">Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${exp[''role'']}">Software Engineer</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${exp[''startDate''] + '' - '' + exp[''endDate'']}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp[''company''] + '' - '' + exp[''location'']}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp[''description''] != null}" th:text="${exp[''description'']}">Description</div>
            <ul class="bullet-list" th:if="${exp[''bullets''] != null}">
                <li class="bullet-item" th:each="bullet : ${exp[''bullets'']}" th:text="${bullet}">Bullet point</li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null and educationSection.content != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${edu[''degree'']}">B.S. Computer Science</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${edu[''startDate''] + '' - '' + edu[''endDate'']}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu[''institution''] + '' - '' + edu[''location'']}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu[''gpa''] != null}" th:text="${''GPA: '' + edu[''gpa'']}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null and projectsSection.content != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td>
                        <span th:text="${proj[''name'']}">Project Name</span>
                        <span th:if="${proj[''link''] != null and proj[''link''] != ''''}" style="font-weight: normal; font-size: 9.5pt;">
                            (<a th:href="${proj[''link'']}" th:text="${proj[''link'']}">Link</a>)
                        </span>
                    </td>
                    <td style="text-align: right; color: #1ABC9C;" th:if="${proj[''date''] != null}" th:text="${proj[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj[''technologies''] != null}" th:text="${''Technologies: '' + proj[''technologies'']}">Java, Spring</div>
            <div class="item-description" th:if="${proj[''description''] != null}" th:text="${proj[''description'']}">Project details.</div>
        </div>
    </div>

    <!-- CERTIFICATIONS SECTION -->
    <div class="section" th:if="${certificationsSection != null and certificationsSection.content != null}">
        <div class="section-title">Certifications</div>
        <div class="item" th:each="cert : ${certificationsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${cert[''name'']}">AWS Certified Solutions Architect</td>
                    <td style="text-align: right; color: #1ABC9C;" th:if="${cert[''date''] != null}" th:text="${cert[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${cert[''issuer'']}">Amazon Web Services</div>
            <div class="item-description" th:if="${cert[''description''] != null and cert[''description''] != ''''}" th:text="${cert[''description'']}">Description</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null and skillsSection.content != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup[''category''] + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup[''skills''], '' , '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null and achievementsSection.content != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach[''title'']}">Award</strong>
                <span th:if="${ach[''date''] != null}" th:text="${'' ('' + ach[''date''] + '')''}"> (2023)</span>
                <span th:if="${ach[''description''] != null}" th:text="${'' - '' + ach[''description'']}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>' WHERE name = 'Modern-Photo';

-- Update 'Modern-NoPhoto'
UPDATE templates SET html_content = '<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>Resume</title>
    <style type="text/css">
        body { font-family: "Helvetica Neue", Arial, sans-serif; margin: 30px; color: #2C3E50; line-height: 1.4; font-size: 10pt; }
        .header { background-color: #34495E; color: white; padding: 25px; margin-bottom: 25px; border-bottom: 4px solid #1ABC9C; }
        .name { font-size: 24pt; font-weight: bold; margin: 0; text-transform: uppercase; letter-spacing: 1px; }
        .title { font-size: 13pt; color: #1ABC9C; margin-top: 3px; font-weight: bold; }
        .contact { font-size: 9.5pt; margin-top: 8px; opacity: 0.9; }
        .contact-item { margin-right: 10px; }
        .links { font-size: 9pt; margin-top: 5px; }
        .links a { color: #1ABC9C; text-decoration: none; margin-right: 10px; font-weight: bold; }
        .section { margin-bottom: 20px; }
        .section-title { font-size: 12pt; font-weight: bold; text-transform: uppercase; border-bottom: 2px solid #1ABC9C; padding-bottom: 3px; margin-bottom: 8px; color: #34495E; letter-spacing: 0.5px; }
        .profile-summary { font-size: 9.5pt; text-align: justify; color: #34495E; }
        .item { margin-bottom: 12px; }
        .item-title-table { width: 100%; }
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
        <div th:if="${personalInfoSection != null and personalInfoSection.content != null}">
            <div class="name" th:text="${personalInfoSection.content[''fullName'']}">John Doe</div>
            <div class="title" th:if="${personalInfoSection.content[''title''] != null and personalInfoSection.content[''title''] != ''''}" th:text="${personalInfoSection.content[''title'']}">Software Engineer</div>
            <div class="contact">
                <span class="contact-item" th:text="${personalInfoSection.content[''email'']}">john.doe@example.com</span>
                <span class="contact-item" th:if="${personalInfoSection.content[''location''] != null and personalInfoSection.content[''location''] != ''''}" th:text="''| '' + ${personalInfoSection.content[''location'']}">| San Francisco, CA</span>
            </div>
            <div class="links">
                <a th:if="${personalInfoSection.content[''linkedinUrl''] != null and personalInfoSection.content[''linkedinUrl''] != ''''}" th:href="${personalInfoSection.content[''linkedinUrl'']}">LinkedIn</a>
                <a th:if="${personalInfoSection.content[''githubUrl''] != null and personalInfoSection.content[''githubUrl''] != ''''}" th:href="${personalInfoSection.content[''githubUrl'']}">GitHub</a>
                <a th:if="${personalInfoSection.content[''portfolioUrl''] != null and personalInfoSection.content[''portfolioUrl''] != ''''}" th:href="${personalInfoSection.content[''portfolioUrl'']}">Portfolio</a>
                <a th:if="${personalInfoSection.content[''leetcodeUrl''] != null and personalInfoSection.content[''leetcodeUrl''] != ''''}" th:href="${personalInfoSection.content[''leetcodeUrl'']}">LeetCode</a>
            </div>
        </div>
        <div th:if="${personalInfoSection == null or personalInfoSection.content == null}">
            <div class="name" th:text="${user.firstName + '' '' + user.lastName}">John Doe</div>
            <div class="contact">
                <span class="contact-item" th:text="${user.email}">john.doe@example.com</span>
            </div>
        </div>
    </div>

    <!-- PROFILE SECTION -->
    <div class="section" th:if="${profileSection != null and profileSection.content != null}">
        <div class="section-title">Summary</div>
        <div class="profile-summary" th:text="${profileSection.content[''summary'']}">Summary text</div>
    </div>

    <!-- EXPERIENCE SECTION -->
    <div class="section" th:if="${experienceSection != null and experienceSection.content != null}">
        <div class="section-title">Experience</div>
        <div class="item" th:each="exp : ${experienceSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${exp[''role'']}">Software Engineer</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${exp[''startDate''] + '' - '' + exp[''endDate'']}">Jan 2022 - Present</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${exp[''company''] + '' - '' + exp[''location'']}">Acme Corp - Tech City</div>
            <div class="item-description" th:if="${exp[''description''] != null}" th:text="${exp[''description'']}">Description</div>
            <ul class="bullet-list" th:if="${exp[''bullets''] != null}">
                <li class="bullet-item" th:each="bullet : ${exp[''bullets'']}" th:text="${bullet}">Bullet point</li>
            </ul>
        </div>
    </div>

    <!-- EDUCATION SECTION -->
    <div class="section" th:if="${educationSection != null and educationSection.content != null}">
        <div class="section-title">Education</div>
        <div class="item" th:each="edu : ${educationSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${edu[''degree'']}">B.S. Computer Science</td>
                    <td style="text-align: right; color: #1ABC9C;" th:text="${edu[''startDate''] + '' - '' + edu[''endDate'']}">Sep 2018 - May 2022</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${edu[''institution''] + '' - '' + edu[''location'']}">Tech University - College Town</div>
            <div class="item-details" th:if="${edu[''gpa''] != null}" th:text="${''GPA: '' + edu[''gpa'']}">GPA: 3.8</div>
        </div>
    </div>

    <!-- PROJECTS SECTION -->
    <div class="section" th:if="${projectsSection != null and projectsSection.content != null}">
        <div class="section-title">Projects</div>
        <div class="item" th:each="proj : ${projectsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td>
                        <span th:text="${proj[''name'']}">Project Name</span>
                        <span th:if="${proj[''link''] != null and proj[''link''] != ''''}" style="font-weight: normal; font-size: 9.5pt;">
                            (<a th:href="${proj[''link'']}" th:text="${proj[''link'']}">Link</a>)
                        </span>
                    </td>
                    <td style="text-align: right; color: #1ABC9C;" th:if="${proj[''date''] != null}" th:text="${proj[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:if="${proj[''technologies''] != null}" th:text="${''Technologies: '' + proj[''technologies'']}">Java, Spring</div>
            <div class="item-description" th:if="${proj[''description''] != null}" th:text="${proj[''description'']}">Project details.</div>
        </div>
    </div>

    <!-- CERTIFICATIONS SECTION -->
    <div class="section" th:if="${certificationsSection != null and certificationsSection.content != null}">
        <div class="section-title">Certifications</div>
        <div class="item" th:each="cert : ${certificationsSection.content}">
            <table class="item-title-table">
                <tr class="item-title-row">
                    <td th:text="${cert[''name'']}">AWS Certified Solutions Architect</td>
                    <td style="text-align: right; color: #1ABC9C;" th:if="${cert[''date''] != null}" th:text="${cert[''date'']}">2023</td>
                </tr>
            </table>
            <div class="item-subtitle-row" th:text="${cert[''issuer'']}">Amazon Web Services</div>
            <div class="item-description" th:if="${cert[''description''] != null and cert[''description''] != ''''}" th:text="${cert[''description'']}">Description</div>
        </div>
    </div>

    <!-- SKILLS SECTION -->
    <div class="section" th:if="${skillsSection != null and skillsSection.content != null}">
        <div class="section-title">Skills</div>
        <div class="skills-grid">
            <div style="margin-bottom: 5px;" th:each="skillGroup : ${skillsSection.content}">
                <span class="skills-category" th:text="${skillGroup[''category''] + '': ''}">Languages:</span>
                <span class="skills-list" th:text="${#strings.listJoin(skillGroup[''skills''], '' , '')}">Java, Python</span>
            </div>
        </div>
    </div>

    <!-- ACHIEVEMENTS SECTION -->
    <div class="section" th:if="${achievementsSection != null and achievementsSection.content != null}">
        <div class="section-title">Achievements</div>
        <ul class="bullet-list">
            <li class="bullet-item" th:each="ach : ${achievementsSection.content}">
                <strong th:text="${ach[''title'']}">Award</strong>
                <span th:if="${ach[''date''] != null}" th:text="${'' ('' + ach[''date''] + '')''}"> (2023)</span>
                <span th:if="${ach[''description''] != null}" th:text="${'' - '' + ach[''description'']}"> - Description</span>
            </li>
        </ul>
    </div>
</body>
</html>' WHERE name = 'Modern-NoPhoto';
