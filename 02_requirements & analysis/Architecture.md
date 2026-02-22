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
│   │               ├── services/                      
│   │               │   ├── GoalService.java          
│   │               │   ├── ChildService.java         
│   │               │   ├── ChildGoalService.java     
│   │               │   ├── EvaluationService.java    
│   │               │   ├── SchoolService.java        
│   │               │   ├── UserService.java          
│   │               │   └── AuditService.java   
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
│   │               ├── security/                          
│   │               │   ├── CustomUserDetails.java    
│   │               │   ├── CustomUserDetailsService.java          
│   │               │   ├── JwtAuthenticationEntryPoint.java   
│   │               │   ├── JwtAuthenticationFilter.java   
│   │               │   └── JwtUtil.java     
│   │               │
│   │               ├── controller/                      
│   │               │   ├── .java          
│   │               │   ├── .java           
│   │               │   ├── .java       
│   │               │   ├── .java      
│   │               │   ├── .java          
│   │               │   ├── .java            
│   │               │   └── .java            
│   │               │
│   │               └── util/                                
│   │                  ├── ChildIdGenerator.java                
│   │                   └── DomainAbbreviationMapper.java                                
│   │   
│   │   
│   ├── main/resources/
│   │               ├── application.properties                               
│   │               └── .sql                                    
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
├── 01_administration/
│   ├── links research.md
│   ├── planning & agenda.md
│   ├── vooronderzoek iac.md   
│   └── voorstel project.md
│
├── 02_Requirements & Analysis/
│   ├── SRS.md
│   ├── Functionaliteiten.md
│   ├── rechten & toegang.md   
│   ├── Flow_AssignGoal.puml
│   ├── Flow_FindChild.puml
│   └── Flow_Login.puml
│    
├── 03_design/
│   ├── ERD.puml
│   ├── Sequence_AssignGoal.puml
│   ├── Sequence_EnrollChild.puml
│   ├── Sequence_SchoolAccess.puml
│   └── Architecture.md
│
└── 04_domain/
    ├── EntityClassDiagram.puml
    ├── database schema
    ├── project summary.md
    ├── explained controllers.md
    ├── explained datainitializer.md
    ├── explained dto's.md   
    ├── explained exceptions.md
    ├── explained goalsimport.md
    ├── explained mappers.md   
    ├── explained repositories.md
    ├── explained security & jwt.md
    ├── explained services.md   
    └── explained testing.md     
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