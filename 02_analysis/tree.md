```
Includo/
│
├── src/ (backend)
│   ├── main/java/
│   │           └── org/evavdb/includo/
│   │               │
│   │               ├── IncludoApplication.java 
│   │               │
│   │               ├── config/                 
│   │               │   ├── SecurityConfig.java 
│   │               │   └── DataInitializer.java
│   │               │
│   │               ├── security/                          
│   │               │   ├── CustomUserDetails.java    
│   │               │   ├── CustomUserDetailsService.java          
│   │               │   ├── JwtAuthenticationEntryPoint.java   
│   │               │   ├── JwtAuthenticationFilter.java   
│   │               │   └── JwtUtil.java  
│   │               │
│   │               ├── entities/
│   │               │   ├── AuditLog.java                            
│   │               │   ├── Child.java           
│   │               │   ├── ChildGoal.java          
│   │               │   ├── Evaluation.java      
│   │               │   ├── Goal.java     
│   │               │   ├── GoalStatus.java (enum)       
│   │               │   ├── School.java           
│   │               │   ├── User.java           
│   │               │   └── UserRole.java (enum)
│   │               │
│   │               ├── repositories/             
│   │               │   ├── GoalRepository.java 
│   │               │   ├── ChildRepository.java     
│   │               │   ├── ChildGoalRepository.java 
│   │               │   ├── EvaluationRepository.java
│   │               │   ├── SchoolRepository.java   
│   │               │   ├── UserRepository.java      
│   │               │   └── AuditLogRepository.java 
│   │               │  
│   │               ├── services/              
│   │               │   ├── AuditService.java                  
│   │               │   ├── GoalService.java          
│   │               │   ├── ChildService.java         
│   │               │   ├── ChildGoalService.java     
│   │               │   ├── EvaluationService.java    
│   │               │   ├── ReportService.java 
│   │               │   ├── OdsImportService.java    
│   │               │   ├── SchoolService.java        
│   │               │   ├── UserService.java          
│   │               │   └── FileStorageService.java   
│   │               │
│   │               ├── controller/                      
│   │               │   ├── AuditController.java          
│   │               │   ├── AuthController.java           
│   │               │   ├── ChildController.java        
│   │               │   ├── ChildGoalController.java
│   │               │   ├── ConfigController.java        
│   │               │   ├── EvaluationController.java          
│   │               │   ├── GoalController.java                      
│   │               │   ├── ReportController.java       
│   │               │   ├── SchoolController.java          
│   │               │   └── UserController.java       
│   │               │ 
│   │               ├── dto/                          
│   │               │   ├── request/              
│   │               │   │   ├── AddEvaluationRequest.java             
│   │               │   │   ├── AssignGoalRequest.java         
│   │               │   │   ├── ChangePasswordRequest.java        
│   │               │   │   ├── CreateChildRequest.java   
│   │               │   │   ├── CreateCustomGoalRequest.java    
│   │               │   │   ├── CreateSchoolRequest.java
│   │               │   │   ├── CreateUserRequest.java
│   │               │   │   ├── LoginRequest.java    
│   │               │   │   ├── UpdateChildGoalRequest.java
│   │               │   │   ├── UpdateChildRequest.java   
│   │               │   │   ├── UpdateCustomGoalRequest.java    
│   │               │   │   ├── UpdateSchoolRequest.java
│   │               │   │   └── UpdateUserRequest.java   
│   │               │   │                 
│   │               │   └── response/            
│   │               │       ├── AdminContactResponse.java
│   │               │       ├── AuditLogResponse.java                     
│   │               │       ├── AuthResponse.java        
│   │               │       ├── ChildGoalResponse.java   
│   │               │       ├── ChildResponse.java    
│   │               │       ├── ChildSummaryDTO.java
│   │               │       ├── EvaluationResponse.java
│   │               │       ├── GoalResponse.java
│   │               │       ├── GoalImportStatusResponse.java            
│   │               │       ├── GoalSummaryDTO.java
│   │               │       ├── ImportResultResponse.java
│   │               │       ├── SchoolResponse.java   
│   │               │       ├── SchoolSummaryDTO.java    
│   │               │       ├── UserResponse.java
│   │               │       └── UserSummaryDTO.java   
│   │               │
│   │               ├── mappers/                      
│   │               │   ├── ChildMapper.java          
│   │               │   ├── UserMapper.java           
│   │               │   ├── SchoolMapper.java       
│   │               │   ├── GoalMapper.java      
│   │               │   ├── ChildGoalMapper.java          
│   │               │   ├── EvaluationMapper.java            
│   │               │   └── AuthMapper.java          
│   │               │     
│   │               ├── exceptions/                         
│   │               │   ├── GlobalExceptionHandler.java 
│   │               │   ├── AccessDeniedHandler.java       
│   │               │   ├── BusinessRuleException.java  
│   │               │   ├── DataImportException.java 
│   │               │   ├── DuplicateResourceException.java       
│   │               │   ├── FileUploadException.java    
│   │               │   ├── ResourceNotFoundException.java 
│   │               │   ├── UnauthorizedException.java              
│   │               │   └── ValidationException.java
│   │               │
│   │               └── util/                                
│   │                   ├── ChildIdGenerator.java                
│   │                   └── DomainAbbreviationMapper.java                                
│   │   
│   │   
│   ├── main/resources/
│   │               ├── application.properties                               
│   │               └── static/
│   │                   ├── icon.png   
│   │                   └── includo-logo.png                                                                
│   │                                           
│   │
│   ├── test/java/
│   │       └── org/evavdb1/includo/
│   │               ├── IncludoApplicationTests 
│   │               │
│   │               ├── security/ 
│   │               │   └── JwtUtilTest.java
│   │               │
│   │               ├── services/    
│   │               │   ├── ChildServiceTest.java
│   │               │   └── UserServiceTest.java
│   │               │
│   │               ├── services/    
│   │               │   └── ChildIdGeneratorTest.java
│   │               │
│   │               └── controllers/ 
│   │                   └── AuthControllerIntegrationTest.java
│   │
│   ├── test/resources/
│   │               └── application-test.properties                               
│   │                                  
│   │
│   └── uploaded_iac_documents/
│      
│      
├─ frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/
│   │   │   │   ├── audit/
│   │   │   │   │   ├── audit.component.css
│   │   │   │   │   ├── audit.component.html
│   │   │   │   │   └── audit.component.ts
│   │   │   │   │
│   │   │   │   ├── batch/
│   │   │   │   │   ├── batch.component.css
│   │   │   │   │   ├── batch.component.html
│   │   │   │   │   └── batch.component.ts
│   │   │   │   │
│   │   │   │   ├── children/
│   │   │   │   │      ├── child-aanpak.component.css
│   │   │   │   │      ├── child-aanpak.component.html
│   │   │   │   │      ├── child-aanpak.component.ts
│   │   │   │   │      ├── child-beginsituatie.component.css
│   │   │   │   │      ├── child-beginsituatie.component.html
│   │   │   │   │      ├── child-beginsituatie.component.ts
│   │   │   │   │      ├── child-detail.component.css
│   │   │   │   │      ├── child-detail.component.html
│   │   │   │   │      ├── child-detail.component.ts
│   │   │   │   │      ├── child-evaluations.component.css
│   │   │   │   │      ├── child-evaluations.component.html
│   │   │   │   │      ├── child-evaluations.component.ts
│   │   │   │   │      ├── child-form.component.css
│   │   │   │   │      ├── child-form.component.html
│   │   │   │   │      ├── child-form.component.ts
│   │   │   │   │      ├── child-goal.component.css
│   │   │   │   │      ├── child-goal.component.html
│   │   │   │   │      ├── child-goal.component.ts
│   │   │   │   │      ├── child-overview.component.css
│   │   │   │   │      ├── child-overview.component.html
│   │   │   │   │      ├── child-overview.component.ts
│   │   │   │   │      ├── child-reports.component.css
│   │   │   │   │      ├── child-reports.component.html
│   │   │   │   │      ├── child-reports.component.ts
│   │   │   │   │      ├── child-list.component.css
│   │   │   │   │      ├── child-list.component.html
│   │   │   │   │      └── child-list.component.ts
│   │   │   │   │
│   │   │   │   ├── contact/
│   │   │   │   │   ├── contact.component.css
│   │   │   │   │   ├── contact.component.html
│   │   │   │   │   └── contact.component.ts
│   │   │   │   │
│   │   │   │   ├── dashboard/
│   │   │   │   │   ├── dashboard.component.css
│   │   │   │   │   ├── dashboard.component.html
│   │   │   │   │   └── dashboard.component.ts
│   │   │   │   │
│   │   │   │   ├── footer/
│   │   │   │   │   ├── footer.component.css
│   │   │   │   │   ├── footer.component.html
│   │   │   │   │   └── footer.component.ts
│   │   │   │   │
│   │   │   │   ├── goals-catalog/
│   │   │   │   │   ├── goals-catalog.component.css
│   │   │   │   │   ├── goals-catalog.component.html
│   │   │   │   │   └── goals-catalog.component.ts
│   │   │   │   │   
│   │   │   │   ├── goals-import/
│   │   │   │   │   ├── goals-import.component.css
│   │   │   │   │   ├── goals-import.component.html
│   │   │   │   │   └── goals-import.component.ts
│   │   │   │   │
│   │   │   │   ├── header/
│   │   │   │   │   ├── header.component.css
│   │   │   │   │   ├── header.component.html
│   │   │   │   │   └── header.component.ts
│   │   │   │   │
│   │   │   │   ├── login/
│   │   │   │   │   ├── login.component.css
│   │   │   │   │   ├── login.component.html
│   │   │   │   │   └── login.component.ts
│   │   │   │   │
│   │   │   │   ├── schools/
│   │   │   │   │   ├── schools.component.css
│   │   │   │   │   ├── schools.component.html
│   │   │   │   │   └── schools.component.ts
│   │   │   │   │
│   │   │   │   └── users/
│   │   │   │       ├── users.component.css
│   │   │   │       ├── users.component.html
│   │   │   │       └── users.component.ts
│   │   │   │    
│   │   │   ├── guards/
│   │   │   │   └── auth-guard.ts   
│   │   │   │    
│   │   │   ├── interceptors/
│   │   │   │   └── auth.interceptor.ts   
│   │   │   │
│   │   │   ├── models/
│   │   │   │   ├── auth-response.model.ts
│   │   │   │   ├── child.model.ts
│   │   │   │   ├── child-summary.model.ts
│   │   │   │   ├── goal.model.ts
│   │   │   │   ├── import.model.ts
│   │   │   │   ├── report.model.ts
│   │   │   │   └── user.model.ts
│   │   │   │   
│   │   │   ├── services/
│   │   │   │   ├── api.service.ts
│   │   │   │   ├── auth.interceptor.ts
│   │   │   │   ├── auth.service.ts
│   │   │   │   ├── child.service.ts
│   │   │   │   └── child-state.service.ts
│   │   │   │
│   │   │   ├── app.component.html
│   │   │   ├── app.config.ts
│   │   │   ├── app.routes.ts
│   │   │   └── app.component.ts
│   │   │
│   │   ├── assets/
│   │   │   ├── gebruiker-banner.png
│   │   │   ├── gebruiker-logo.png
│   │   │   ├── icon.png
│   │   │   └── includo-logo.png
│   │   │
│   │   ├── environments/
│   │   │   └── environment.ts
│   │   │  
│   │   ├── index.html
│   │   ├── main.ts
│   │   └── styles.css
│   │
│   ├── Dockerfile   
│   ├── angular.json
│   ├── package.json
│   ├── proxy.conf.json
│   ├── tsconfig.app.json
│   ├── tsconfig.json
│   └── tsconfig.spec.json
│    
│                  
├── README
├── pom.xml
├── docker-compose.yml
├── Dockerfile
├── .gitignore      
├── backup.sql
├── TODO Long Term.md
│
│
├── 01_research/
│   ├── links research.md
│   ├── planning & agenda.md
│   ├── vooronderzoek iac.md   
│   └── voorstel project.md
│
├── 02_analysis/
│   ├── Architecture.md
│   ├── EntityClassDiagram.puml
│   ├── EntityRelationDiagram.puml
│   ├── Functionaliteiten.md 
│   ├── SoftwareRequirementsSpecifications.md
│   ├── rechten & toegang.md
│   ├── tree.md
│   └── diagrams/
│       ├── Flow_AssignGoal.puml
│       ├── Flow_FindChild.puml
│       ├── Flow_Login.puml
│       ├── Sequence_AssignGoal.puml
│       ├── Sequence_EnrollChild.puml
│       └── Sequence_SchoolAccess.puml  
│
└── 03_backend output/
    ├── api-docs.json
    ├── Gebruikshandleiding Includo.pdf
    ├── Swagger UI.pdf
    └── Testscenario's Includo.pdf   
```     
---

## KEY RELATIONSHIPS

Goal (1) ←→ (M) ChildGoal (M) ←→ (1) Child
                    ↓
              Evaluation (M)
                    ↓
              Comment (M) [optional, or integrated in Evaluation]

User (1) ←→ (M) Evaluation (who evaluated)
User (1) ←→ (M) Comment (who commented)
User (1) ←→ (M) AuditLog (who accessed what child)

Child (1) ←→ (1) IacDocument

---

## MAVEN DEPENDENCIES (pom.xml)
- spring-boot-starter-web
- spring-boot-starter-data-jpa
- spring-boot-starter-security
- spring-boot-starter-validation
- MySQL (or h2 for testing)
- DTO mapping
- springdoc-openapi-ui (Swagger/OpenAPI documentation)
- poi / poi-ooxml (for Excel import)
- flyway (database migrations)

---

## NOTES
1. This structure follows standard Spring Boot best practices
2. Clear separation of concerns: Controller → Service → Repository → Domain
3. DTOs prevent exposing internal entities directly
4. Security layer handles authentication and authorization
5. Exception handling centralized in GlobalExceptionHandler
6. Audit logging tracks who accessed/modified data
7. File storage for IAC documents separate from database
8. Test structure mirrors main structure

---
