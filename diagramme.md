# DIAGRAMME D’ARCHITECTURE (GLOBAL)   

+----------------------------+
                        |     AuthenticationController|
                        |  (/api/v1/auth-service/*)   |
                        +-------------+--------------+
                                      |
                                      v
                        +-----------------------------+
                        |     AuthenticationService    |
                        +-----------------------------+
                         |   register() / login()
                         | 
                         v
        +---------------------------------+      +--------------------+
        |       UserRepository            |      |   RoleRepository   |
        +---------------------------------+      +--------------------+
        | save(), findByEmail()           |      | findByRole()       |
        +---------------------------------+      +--------------------+

                                      |
                                      v
                        +---------------------------+
                        |        JwtService         |
                        +---------------------------+
                        | generateToken()           |
                        | validateToken()           |
                        | extractUserName()         |
                        +---------------------------+

----------------------------------------- SECURITY LAYER -----------------------------------------

                        +--------------------------------------------------+
                        |            SecurityConfiguration                 |
                        +--------------------------------------------------+
                        | - Configure HttpSecurity                         |
                        | - Disable CSRF                                   |
                        | - Permit /auth-service routes                    |
                        | - Protect all other endpoints                    |
                        | - Add JwtAuthenticationFilter                    |
                        +----------------------+---------------------------+
                                               |
                                               v
                          +---------------------------------------------+
                          |        JwtAuthenticationFilter              |
                          +---------------------------------------------+
                          | Intercepte chaque requête HTTP              |
                          | - Lire header Authorization                 |
                          | - Extraire token Bearer                     |
                          | - Valider JWT via JwtService                |
                          | - Charger UserDetails                       |
                          | - Injecter authentication dans SecurityContext |
                          +---------------------------------------------+


User ---> AuthenticationController ---> AuthenticationService ---> UserRepository
|                               |                              |
|                               |                              |
|                               ---> JwtService.generateToken()
|                               <--- JWT token
<--- accessToken + refreshToken
