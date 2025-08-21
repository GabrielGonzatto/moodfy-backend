# 🎵 Moodfy
![GIF do funcionamento](https://media1.giphy.com/media/v1.Y2lkPTc5MGI3NjExMjlpZW5zdXV4N29naXdjc2U0OXdxZzkxOXY1Yjd5am1jYnprMXRubiZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/iw3xU1qFWElWzzYy0R/giphy.gif)

# 📝 Descrição e Funcionalidades
O Moodfy é um sistema web que gera playlists personalizadas utilizando Inteligência Artificial. O usuário digita no prompt como deseja a playlist, incluindo estilos musicais, gêneros, artistas e até sentimentos. O backend é responsável por interpretar o prompt usando o GPT-4.0 mini e gerar a lista de músicas. Em seguida, ele consulta a API do Deezer para buscar informações detalhadas de cada música. O sistema permite que o usuário regenere uma música específica da playlist ou a delete. Para garantir segurança e controle de acesso, o backend utiliza Spring Security, e para limitar requisições e evitar abusos, utiliza Bucket4j.

# 💻 Tecnologias
O backend foi desenvolvido em Java 17 utilizando Spring Boot 3.5.4, com dependências de Spring Web para APIs REST, Spring WebFlux para requisições reativas, Spring Security para autenticação e autorização, Bucket4j para limitação de requisições, e bibliotecas de teste como Reactor Test e Spring Boot Starter Test.
