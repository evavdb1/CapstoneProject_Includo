```
Includo/
│
├── src/ (backend)
│v   ├── main/java/
│v   │           └── org/evavdb/includo/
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
│v   │               ├── dto/                          
│v   │               │   ├── request/              
│v   │               │   │   ├── AddEvaluationRequest.java             
│v   │               │   │   ├── AssignGoalRequest.java         
│v   │               │   │   ├── ChangePasswordRequest.java        
│v   │               │   │   ├── CreateChildRequest.java   
│v   │               │   │   ├── CreateCustomGoalRequest.java    
│v   │               │   │   ├── CreateSchoolRequest.java
│v   │               │   │   ├── CreateUserRequest.java
│v   │               │   │   ├── LoginRequest.java    
│v   │               │   │   ├── UpdateChildGoalRequest.java
│v   │               │   │   ├── UpdateChildRequest.java   
│v   │               │   │   ├── UpdateCustomGoalRequest.java    
│v   │               │   │   ├── UpdateSchoolRequest.java
│v   │               │   │   └── UpdateUserRequest.java   
│v   │               │   │                 
│v   │               │   └── response/            
│v   │               │       ├── AdminContactResponse.java
│v   │               │       ├── AuditLogResponse.java                     
│v   │               │       ├── AuthResponse.java        
│v   │               │       ├── ChildGoalResponse.java   
│v   │               │       ├── ChildResponse.java    
│v   │               │       ├── ChildSummaryDTO.java
│v   │               │       ├── EvaluationResponse.java
│v   │               │       ├── GoalResponse.java
│v   │               │       ├── GoalImportStatusResponse.java            
│v   │               │       ├── GoalSummaryDTO.java
│v   │               │       ├── ImportResultResponse.java
│v   │               │       ├── SchoolResponse.java   
│v   │               │       ├── SchoolSummaryDTO.java    
│v   │               │       ├── UserResponse.java
│v   │               │       └── UserSummaryDTO.java   
│v   │               │
│v   │               ├── mappers/                      
│v   │               │   ├── ChildMapper.java          
│v   │               │   ├── UserMapper.java           
│v   │               │   ├── SchoolMapper.java       
│v   │               │   ├── GoalMapper.java      
│v   │               │   ├── ChildGoalMapper.java          
│v   │               │   ├── EvaluationMapper.java            
│v   │               │   └── AuthMapper.java          
│v   │               │     
│v   │               ├── exceptions/                         
│v   │               │   ├── GlobalExceptionHandler.java 
│v   │               │   ├── AccessDeniedHandler.java       
│v   │               │   ├── BusinessRuleException.java  
│v   │               │   ├── DataImportException.java 
│v   │               │   ├── DuplicateResourceException.java       
│v   │               │   ├── FileUploadException.java    
│v   │               │   ├── ResourceNotFoundException.java 
│v   │               │   ├── UnauthorizedException.java              
│v   │               │   └── ValidationException.java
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
│v   │   ├── app/
│v   │   │   ├── components/
│v   │   │   │   ├── audit/
│v   │   │   │   │   ├── audit.component.css
│v   │   │   │   │   ├── audit.component.html
│v   │   │   │   │   └── audit.component.ts
│v   │   │   │   │
│v   │   │   │   ├── batch/
│v   │   │   │   │   ├── batch.component.css
│v   │   │   │   │   ├── batch.component.html
│v   │   │   │   │   └── batch.component.ts
│v   │   │   │   │
│v   │   │   │   ├── children/
│v   │   │   │   │      ├── child-detail.component.css
│v   │   │   │   │      ├── child-detail.component.html
│v   │   │   │   │      ├── child-detail.component.ts
│v   │   │   │   │      ├── child-evaluations.component.css
│v   │   │   │   │      ├── child-evaluations.component.html
│v   │   │   │   │      ├── child-evaluations.component.ts
│v   │   │   │   │      ├── child-form.component.css
│v   │   │   │   │      ├── child-form.component.html
│v   │   │   │   │      ├── child-form.component.ts
│v   │   │   │   │      ├── child-goal.component.css
│v   │   │   │   │      ├── child-goal.component.html
│v   │   │   │   │      ├── child-goal.component.ts
│v   │   │   │   │      ├── child-overview.component.css
│v   │   │   │   │      ├── child-overview.component.html
│v   │   │   │   │      ├── child-overview.component.ts
│v   │   │   │   │      ├── child-reports.component.css
│v   │   │   │   │      ├── child-reports.component.html
│v   │   │   │   │      ├── child-reports.component.ts
│v   │   │   │   │      ├── child-list.component.css
│v   │   │   │   │      ├── child-list.component.html
│v   │   │   │   │      └── child-list.component.ts
│v   │   │   │   │
│v   │   │   │   ├── contact/
│v   │   │   │   │   ├── contact.component.css
│v   │   │   │   │   ├── contact.component.html
│v   │   │   │   │   └── contact.component.ts
│v   │   │   │   │
│v   │   │   │   ├── dashboard/
│v   │   │   │   │   ├── dashboard.component.css
│v   │   │   │   │   ├── dashboard.component.html
│v   │   │   │   │   └── dashboard.component.ts
│v   │   │   │   │
│v   │   │   │   ├── footer/
│v   │   │   │   │   ├── footer.component.css
│v   │   │   │   │   ├── footer.component.html
│v   │   │   │   │   └── footer.component.ts
│v   │   │   │   │
│v   │   │   │   ├── goals-catalog/
│v   │   │   │   │   ├── goals-catalog.component.css
│v   │   │   │   │   ├── goals-catalog.component.html
│v   │   │   │   │   └── goals-catalog.component.ts
│v   │   │   │   │   
│v   │   │   │   ├── goals-import/
│v   │   │   │   │   ├── goals-import.component.css
│v   │   │   │   │   ├── goals-import.component.html
│v   │   │   │   │   └── goals-import.component.ts
│v   │   │   │   │
│v   │   │   │   ├── header/
│v   │   │   │   │   ├── header.component.css
│v   │   │   │   │   ├── header.component.html
│v   │   │   │   │   └── header.component.ts
│v   │   │   │   │
│v   │   │   │   ├── login/
│v   │   │   │   │   ├── login.component.css
│v   │   │   │   │   ├── login.component.html
│v   │   │   │   │   └── login.component.ts
│v   │   │   │   │
│v   │   │   │   ├── schools/
│v   │   │   │   │   ├── schools.component.css
│v   │   │   │   │   ├── schools.component.html
│v   │   │   │   │   └── schools.component.ts
│v   │   │   │   │
│v   │   │   │   └── users/
│v   │   │   │       ├── users.component.css
│v   │   │   │       ├── users.component.html
│v   │   │   │       └── users.component.ts
│v   │   │   │    
│v   │   │   ├── guards/
│v   │   │   │   └── auth-guard.ts   
│v   │   │   │    
│v   │   │   ├── interceptors/
│v   │   │   │   └── auth.interceptor.ts   
│v   │   │   │
│v   │   │   ├── models/
│v   │   │   │   ├── auth-response.model.ts
│v   │   │   │   ├── child.model.ts
│v   │   │   │   ├── child-summary.model.ts
│v   │   │   │   ├── goal.model.ts
│v   │   │   │   ├── import.model.ts
│v   │   │   │   ├── report.model.ts
│v   │   │   │   └── user.model.ts
│v   │   │   │   
│v   │   │   ├── services/
│v   │   │   │   ├── api.service.ts
│v   │   │   │   ├── auth.interceptor.ts
│v   │   │   │   ├── auth.service.ts
│v   │   │   │   ├── child.service.ts
│v   │   │   │   └── child-state.service.ts
│v   │   │   │
│v   │   │   ├── app.component.html
│v   │   │   ├── app.config.ts
│v   │   │   ├── app.routes.ts
│v   │   │   └── app.component.ts
│v   │   │
│   │   ├── assets/
│   │   │   ├── gebruiker-logo.png
│   │   │   └── includo-logo.png
│   │   │
│v   │   ├── environments/
│v   │   │   └── environment.ts
│v   │   │  
│v   │   ├── index.html
│v   │   ├── main.ts
│v   │   └── styles.css
│v   │   
│v   ├── angular.json
│v   ├── package.json
│v   ├── package-lock.json
│v   ├── proxy.conf.json
│v   ├── tsconfig.app.json
│v   ├── tsconfig.json
│v   ├── tsconfig.spec.json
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
│v   ├── Functionaliteiten.md 
│v   ├── SoftwareRequirementsSpecifications.md
│v   ├── rechten & toegang.md
│   ├── tree.md
│v   └── diagrams/
│v       ├── Flow_AssignGoal.puml
│v       ├── Flow_FindChild.puml
│v       ├── Flow_Login.puml
│v       ├── Sequence_AssignGoal.puml
│v       ├── Sequence_EnrollChild.puml
│v       └── Sequence_SchoolAccess.puml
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
 v   └── api-docs.json   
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