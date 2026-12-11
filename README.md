# MacroMaster

Aplicativo Android nativo para automatizar toques na tela usando o serviço de acessibilidade do Android.

## Recursos
- Duração configurável do toque/pressionamento.
- Intervalo configurável entre ações.
- Repetições limitadas ou execução contínua.
- Coordenadas X/Y configuráveis em pixels.
- Controles para iniciar, pausar, retomar e parar.
- Interface escura feita com Jetpack Compose.

## Requisitos
- Android 8.0 (API 26) ou superior.
- Android Studio, JDK 17 e SDK Android 35.

## Como executar
1. Abra este repositório no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Execute o app em um aparelho Android.
4. No MacroMaster, abra **Configurar** e habilite o serviço MacroMaster Gestures.
5. Volte ao app, configure duração, intervalo, repetições e coordenadas X/Y.
6. Toque em **Iniciar**.

## Permissão
O serviço de acessibilidade é necessário para enviar gestos fora do MacroMaster. A ativação é manual nas configurações do Android. O app não lê textos, senhas ou conteúdo da tela.

## Limitações desta versão
- As coordenadas são pixels físicos e variam por aparelho, resolução e orientação.
- Telas protegidas ou aplicativos que bloqueiam automação podem rejeitar os gestos.
- Não há ainda gravador de sequências nem seletor visual de coordenadas.
- Use automação somente em aplicativos nos quais ela seja permitida.
