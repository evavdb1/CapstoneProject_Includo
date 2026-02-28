```
Includo/
│
├── src/ (backend)
│   ├── main/java/
│   │           └── org/evavdb/includo/
│v   │               │
│v   │               ├── IncludoApplication.java 
│v   │               │
│v   │               ├── config/                 
│v   │               │   ├── SecurityConfig.java 
│v   │               │   └── DataInitializer.java
│v   │               │
│v   │               ├── security/                          
│v   │               │   ├── CustomUserDetails.java    
│v   │               │   ├── CustomUserDetailsService.java          
│v   │               │   ├── JwtAuthenticationEntryPoint.java   
│v   │               │   ├── JwtAuthenticationFilter.java   
│v   │               │   └── JwtUtil.java  
│v   │               │
│v   │               ├── entities/
│v   │               │   ├── AuditLog.java                            
│v   │               │   ├── Child.java           
│v   │               │   ├── ChildGoal.java          
│v   │               │   ├── Evaluation.java      
│v   │               │   ├── Goal.java     
│v   │               │   ├── GoalStatus.java (enum)       
│v   │               │   ├── School.java           
│v   │               │   ├── User.java           
│v   │               │   └── UserRole.java (enum)
│v   │               │
│v   │               ├── repositories/             
│v   │               │   ├── GoalRepository.java 
│v   │               │   ├── ChildRepository.java     
│v   │               │   ├── ChildGoalRepository.java 
│v   │               │   ├── EvaluationRepository.java
│v   │               │   ├── SchoolRepository.java   
│v   │               │   ├── UserRepository.java      
│v   │               │   └── AuditLogRepository.java 
│v   │               │  
│v   │               ├── services/              
│v   │               │   ├── AuditService.java                  
│v   │               │   ├── GoalService.java          
│v   │               │   ├── ChildService.java         
│v   │               │   ├── ChildGoalService.java     
│v   │               │   ├── EvaluationService.java    
│v   │               │   ├── ReportService.java 
│v   │               │   ├── OdsImportService.java    
│v   │               │   ├── SchoolService.java        
│v   │               │   ├── UserService.java          
│v   │               │   └── FileStorageService.java   
│v   │               │
│v   │               ├── controller/                      
│v   │               │   ├── AuditController.java          
│v   │               │   ├── AuthController.java           
│v   │               │   ├── ChildController.java        
│v   │               │   ├── ChildGoalController.java
│v   │               │   ├── ConfigController.java        
│v   │               │   ├── EvaluationController.java          
│v   │               │   ├── GoalController.java                      
│v   │               │   ├── ReportController.java       
│v   │               │   ├── SchoolController.java          
│v   │               │   └── UserController.java       
│v   │               │ 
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
│   │               │   │   ├── UpdateEvaluationRequest.java    
│   │               │   │   ├── UpdateSchoolRequest.java
│   │               │   │   └── UpdateUserRequest.java   
│   │               │   │                 
│   │               │   └── response/                 
│   │               │       ├── AuthResponse.java        
│   │               │       ├── ChildGoalResponse.java   
│   │               │       ├── ChildResponse.java    
│   │               │       ├── ChildSummaryDTO.java
│   │               │       ├── EvaluationResponse.java
│   │               │       ├── GoalResponse.java    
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
│v   │               │
│v   │               └── util/                                
│v   │                   ├── ChildIdGenerator.java                
│v   │                   └── DomainAbbreviationMapper.java                                
│v   │   
│v   │   
│   ├── main/resources/
│v   │               ├── application.properties                               
│v   │               ├── static/
│v   │               │   └── includo-logo.png                               
│   │               └── .sql                                    
│v   │                                           
│v   │
│v   ├── test/java/
│v   │       └── org/evavdb1/includo/
│v   │               ├── IncludoApplicationTests 
│v   │               │
│v   │               ├── security/ 
│v   │               │   └── JwtUtilTest.java
│v   │               │
│v   │               ├── services/    
│v   │               │   ├── ChildServiceTest.java
│v   │               │   └── UserServiceTest.java
│v   │               │
│v   │               ├── services/    
│v   │               │   └── ChildIdGeneratorTest.java
│v   │               │
│v   │               └── controllers/ 
│v   │                   └── AuthControllerIntegrationTest.java
│v   │
│v   ├── test/resources/
│v   │               └── application-test.properties                               
│v   │                                  
│v   │
│v   └── uploaded_iac_documents/
│      
│      
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/
│   │   │   │   ├── dashboard/
│   │   │   │   │   ├── dashboard.component.css
│   │   │   │   │   ├── dashboard.component.html
│   │   │   │   │   └── dashboard.component.ts
│   │   │   │   │   
│   │   │   │   ├── login/
│   │   │   │   │   ├── login.component.css
│   │   │   │   │   ├── login.component.html
│   │   │   │   │   └── login.component.ts
│   │   │   │   │
│   │   │   │   ├── header/
│   │   │   │   │   ├── header.component.css
│   │   │   │   │   ├── header.component.html
│   │   │   │   │   └── header.component.ts
│   │   │   │   │
│   │   │   │   └── contact/
│   │   │   │       ├── contact.component.css
│   │   │   │       ├── contact.component.html
│   │   │   │       └── contact.component.ts
│   │   │   │    
│   │   │   ├── guards/
│   │   │   │   └── auth-guard.ts   
│   │   │   │
│   │   │   ├── models/
│   │   │   │   ├── auth-response.model.ts
│   │   │   │   ├── child.model.ts
│   │   │   │   ├── goal.model.ts
│   │   │   │   ├── report.model.ts
│   │   │   │   └── user.model.ts
│   │   │   │   
│   │   │   ├── services/
│   │   │   │   ├── api.service.ts
│   │   │   │   ├── goals-import-status.service.ts
│   │   │   │   └── auth.service.ts
│   │   │   │
│   │   │   ├── app.config.ts
│   │   │   ├── app.routes.ts
│   │   │   └── app.ts
│   │   │
│   │   ├── assets/
│   │   │   ├── gebruiker-logo.png
│   │   │   └── includo-logo.png
│   │   │
│   │   ├── environments/
│   │   │   └── environment.ts
│   │   │  
│   │   ├── index.html
│   │   ├── main.ts
│   │   ├── material-theme.scss
│   │   └── styles.css
│   │   
│   ├── angular.json
│   ├── package.json
│   ├── package-lock.json
│   ├── tsconfig.app.json
│   ├── tsconfig.json
│   ├── tsconfig.spec.json
│   └── README.md
│    
│                  
├── pom.xml         
├── .gitignore      
├── README
│
│
├── 01_research/
│v   ├── links research.md
│   ├── planning & agenda.md
│v   ├── vooronderzoek iac.md   
│v   └── voorstel project.md
│
├── 02_requirements & Analysis/
│   ├── Architecture.md
│v   ├── EntityClassDiagram.puml
│v   ├── EntityRelationDiagram.puml
│v   ├── Flow_AssignGoal.puml
│v   ├── Flow_FindChild.puml
│v   ├── Flow_Login.puml
│v   ├── rechten & toegang.md 
│v   ├── Sequence_AssignGoal.puml
│v   ├── Sequence_EnrollChild.puml
│v   ├── Sequence_SchoolAccess.puml
│v   ├── SoftwareRequirementsSpecifications.md
│   └── Functionaliteiten.md
│    
├v── 03_backendexplained/
│v   ├── project summary.md
│v   ├── explained controllers.md
│v   ├── explained datainitializer.md
│v   ├── explained dto's.md   
│v   ├── explained exceptions.md
│v   ├── explained goalsimport.md
│v   ├── explained mappers.md   
│v   ├── explained repositories.md
│v   ├── explained security & jwt.md
│v   ├── explained services.md   
│v   └── explained testing.md    
│v
└v── 04_backend output/
 v   ├── api-docs.json   
 v   └── Swagger UI 1.pdf    
 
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