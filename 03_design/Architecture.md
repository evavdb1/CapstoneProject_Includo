Includo - Java Spring Boot Application

```
Includo/
│
├── src/
│   ├── main/java/
│   │   │       └── org/evavdb/includo/
│   │   │           │
│   │   │           ├── IncludoApplication.java 
│   │   │           │
│   │   │           ├── config/                 
│   │   │           │   ├── SecurityConfig.java 
│   │   │           │   ├── .java      
│   │   │           │   └── DataInitializer.java
│   │   │           │
│   │   │           ├── entities/
│   │   │           │   ├── AuditLog.java                            
│   │   │           │   ├── Child.java           
│   │   │           │   ├── ChildGoal.java          
│   │   │           │   ├── Evaluation.java      
│   │   │           │   ├── Goal.java     
│   │   │           │   ├── GoalStatus.java        
│   │   │           │   ├── School.java           
│   │   │           │   ├── User.java           
│   │   │           │   └── UserRole.java
│   │   │           │
│   │   │           ├── repositories/             
│   │   │           │   ├── GoalRepository.java 
│   │   │           │   ├── ChildRepository.java     
│   │   │           │   ├── ChildGoalRepository.java 
│   │   │           │   ├── EvaluationRepository.java
│   │   │           │   ├── SchoolRepository.java   
│   │   │           │   ├── UserRepository.java      
│   │   │           │   └── AuditLogRepository.java
│   │   │           │
│   │   │           ├── exception/                         
│   │   │           │   ├── GlobalExceptionHandler.java 
│   │   │           │   ├── AccessDeniedHandler.java       
│   │   │           │   ├── BusinessRuleException.java  
│   │   │           │   ├── DataImportException.java 
│   │   │           │   ├── DuplicateResourceException.java       
│   │   │           │   ├── FileUploadException.java    
│   │   │           │   ├── ResourceNotFoundException.java 
│   │   │           │   ├── UnauthorizedException.java              
│   │   │           │   └── ValidationException.java  
│   │   │           │  
│   │   │           ├── services/                      
│   │   │           │   ├── GoalService.java          
│   │   │           │   ├── ChildService.java         
│   │   │           │   ├── ChildGoalService.java     
│   │   │           │   ├── EvaluationService.java    
│   │   │           │   ├── SchoolService.java        
│   │   │           │   ├── UserService.java          
│   │   │           │   └── AuditService.java   
│   │   │           │
│   │   │           ├── dto/                          
│   │   │           │   ├── request/              
│   │   │           │   │   ├── AddEvaluationRequest.java             
│   │   │           │   │   ├── AssignGoalRequest.java         
│   │   │           │   │   ├── ChangePasswordRequest.java        
│   │   │           │   │   ├── CreateChildRequest.java   
│   │   │           │   │   ├── CreateCustomGoalRequest.java    
│   │   │           │   │   ├── CreateSchoolRequest.java
│   │   │           │   │   ├── CreateUserRequest.java
│   │   │           │   │   ├── LoginRequest.java    
│   │   │           │   │   ├── UpdateChildGoalRequest.java
│   │   │           │   │   ├── UpdateChildRequest.java   
│   │   │           │   │   ├── UpdateEvaluationRequest.java    
│   │   │           │   │   ├── UpdateSchoolRequest.java
│   │   │           │   │   └── UpdateUserRequest.java   
│   │   │           │   │                 
│   │   │           │   └── response/                 
│   │   │           │       ├── AuthResponse.java        
│   │   │           │       ├── ChildGoalResponse.java   
│   │   │           │       ├── ChildResponse.java    
│   │   │           │       ├── ChildSummaryDTO.java
│   │   │           │       ├── EvaluationResponse.java
│   │   │           │       ├── GoalResponse.java    
│   │   │           │       ├── GoalSummaryDTO.java
│   │   │           │       ├── SchoolResponse.java   
│   │   │           │       ├── SchoolSummaryDTO.java    
│   │   │           │       ├── UserResponse.java
│   │   │           │       └── UserSummaryDTO.java   
│   │   │           │
│   │   │           ├── mapper/                      
│   │   │           │   ├── ChildMapper.java          
│   │   │           │   ├── UserMapper.java           
│   │   │           │   ├── SchoolMapper.java       
│   │   │           │   ├── GoalMapper.java      
│   │   │           │   ├── ChildGoalMapper.java          
│   │   │           │   ├── EvaluationMapper.java            
│   │   │           │   └── AuthMapper.java       
│   │   │           │
│   │   │           ├── security/                          
│   │   │           │   ├── .java    
│   │   │           │   ├── .java          
│   │   │           │   ├── .java   
│   │   │           │   └── .java     
│   │   │           │
│   │   │           ├── controller/                      
│   │   │           │   ├── .java          
│   │   │           │   ├── .java           
│   │   │           │   ├── .java       
│   │   │           │   ├── .java      
│   │   │           │   ├── .java          
│   │   │           │   ├── .java            
│   │   │           │   └── .java            
│   │   │           │
│   │   │           └── util/                                
│   │   │               ├── ChildIdGenerator.java                
│   │   │               ├── DomainAbbreviationMapper.java             
│   │   │               └── .java                   
│   │   │
│   │   │
│   │   └── resources/
│   │       ├── application.properties                      
│   │       ├── application-dev.properties                  
│   │       ├── application-prod.properties
│   │       ├── application-test.properties                       
│   │       ├── .sql                                    
│   │       ├── .sql                                  
│   │       │
│   │       ├── static/                                     
│   │       │   └── index.html                                                                
│   │       │
│   │       └── db/
│   │           └── migration/                              
│   │               ├── V1__create_tables.sql
│   │               └── V2__insert_goals.sql
│   │
│   │
│   │
│   ├── test/java/
│   │       └── org/evavdb1/includo/
│   │               │
│   │               ├── IncludoApplicationtest 
│   │               │
│   │               ├── repository/ 
│   │               │   ├── GoalRepositoryTest.java
│   │               │   ├── ChildRepositoryTest.java
│   │               │   └── ChildGoalRepositoryTest.java
│   │               │
│   │               ├── service/    
│   │               │   ├── GoalServiceTest.java
│   │               │   ├── ChildServiceTest.java
│   │               │   └── ChildGoalServiceTest.java
│   │               │
│   │               └── controller/ 
│   │                   ├── GoalControllerTest.java
│   │                   ├── ChildControllerTest.java
│   │                    └── ChildGoalControllerTest.java
│   │
│   └── uploaded_iac_documents/
│            
│                  
├── pom.xml         
├── .gitignore      
├── CONFIG_README.md
│
│
├── 01_administration/
│   ├── links doelen & IAC.md
│   ├── planning.md
│   ├── vooronderzoek iac.md   
│   └── voorstel project.md
│
├── 02_Requirements & Analysis/
│   ├── SRS.md
│   ├── Functionaliteiten.md
│   ├── Rechten & toegang.md   
│   ├── Flow_AssignGoal.puml
│   ├── Flow_Evaluate.puml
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
├── 04_domain/
│   ├── EntityClassDiagram.puml
│   ├── database schema
│   ├── mappers explained.md
│   ├── exceptions explained.md
│   ├── dto's erxplained.md
│   ├── repositories explained.md   
│   └── services explained.md
│    
├── 05_testing/
│   ├── TestPlan.pdf
│   ├── TestCases.xlsx
│   └── TestReport.pdf
│
└── 06_deployment/
    ├── DeploymentDiagram.png
    ├── InstallationGuide.pdf
    └── UserManual.pdf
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