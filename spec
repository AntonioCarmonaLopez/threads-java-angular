Título
THREAD

Problema que se quiere resolver
Encola trabajo simulado y observa cómo los workers disponibles ejecutan tareas en paralelo. Cuando el pool se llena, las tareas restantes esperan en una cola FIFO.

Contexto de uso
se crea instancia spring boot expecificando el numero de hilos que se utilizaran

Objetivo
Front end para crear tareas 

Alcance
- Incluye:
  - Tabla con estados de las tareas encoladas
  - Estadisticas de tareas finalizadas
  - pagina hilos para ver el estado de los hilos
- No incluye:

Comportamiento esperado
- Front end para crear tareas donde se especifica nombre, duración y si esta tarea finaliza correctamente o no 
- cuadro con las estadisticas de la cola
- si una tarea falla, se vuelve a encolar
- si ya no quedan hilos dispinibles tarean sen encola

Criterios de aceptación
- cada tarea debe tener nombre, duración entre 0 y 60000ms y si esta finaliza bien o no, la segunda vez que se encola termina bien

