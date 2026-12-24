package com.incidencias;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class IncidenciaController {

    

    

    private final List<Incidencia> incidencias = new ArrayList<>(List.of(
            new Incidencia(1L, "No funciona el login", "ABIERTA"),
            new Incidencia(2L, "Error al exportar", "CERRADA")
            ));
    
    private final AtomicLong siguienteId = new AtomicLong(3);


    @GetMapping("/incidencias")
    public List<Incidencia> listar() {
        return incidencias;
    }   

    
    // {id} es la parte variable de la ruta
    @GetMapping("/incidencias/{id}")
    public ResponseEntity<Incidencia> listarPorId(@PathVariable Long id){
      
        // Recorre la lista hasta encontrar el id
        for(Incidencia i : incidencias){
          if(i.id().equals(id)){
              return ResponseEntity.ok(i); //200 con la incidencia
          }
        }

      return ResponseEntity.notFound().build(); //404 sin contenido
    }

   @PostMapping("/incidencias") 
    public ResponseEntity<Incidencia> crearIncidencia(@RequestBody NuevaIncidencia valor ){
       // List<Long> valoresId = new ArrayList<>();
       // for(Incidencia i : incidencias ){
       //     valoresId.add(i.id());
       // }
       //
       // valoresId.sort(Comparator.naturalOrder());
       //
       // long idNueva= valoresId.get(valoresId.size()-1)+1;

       Incidencia nuevaIncidencia = new Incidencia(siguienteId.getAndIncrement(), valor.titulo(), valor.estado());

        incidencias.add(nuevaIncidencia); 
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaIncidencia);
    }


   @DeleteMapping("/incidencias/{id}")
   public ResponseEntity<Void> borrar(@PathVariable Long id) {
       boolean borrado = incidencias.removeIf(a -> a.id().equals(id));
       if (borrado == true){
           return ResponseEntity.noContent().build();
       }
           return ResponseEntity.notFound().build();
       

   }

   @PutMapping("/incidencias/{id}")
   public ResponseEntity<Incidencia> actualizar(@PathVariable Long id, @RequestBody NuevaIncidencia valor) {
       Incidencia incidenciaActualizada = new Incidencia(id, valor.titulo(), valor.estado());

       for (int i =0; i<incidencias.size(); i++){
           if(incidencias.get(i).id().equals(id)){
               incidencias.set(i, incidenciaActualizada);
               return ResponseEntity.ok(incidenciaActualizada);
           }
       }

       return ResponseEntity.notFound().build();
   }
}

