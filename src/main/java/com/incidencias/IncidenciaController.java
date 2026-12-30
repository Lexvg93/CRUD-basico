package com.incidencias;


import java.net.URI;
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

    private final IncidenciaService servicio;

    public IncidenciaController(IncidenciaService servicio){
        this.servicio = servicio;
    }


    @GetMapping("/incidencias")
    public List<Incidencia> listar() {
        return servicio.listar();
    }   

    
    // {id} es la parte variable de la ruta
    @GetMapping("/incidencias/{id}")
    public ResponseEntity<Incidencia> listarPorId(@PathVariable Long id){
        return servicio.buscarPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
        
    }

   @PostMapping("/incidencias") 
    public ResponseEntity<Incidencia> crearIncidencia(@RequestBody NuevaIncidencia valor ){
      Incidencia crearIncidencia = servicio.crear(valor);
      return ResponseEntity
                .created(URI.create("/api/incidencias/"+crearIncidencia.id()))
                .body(crearIncidencia);
    }


   @DeleteMapping("/incidencias/{id}")
   public ResponseEntity<Void> borrar(@PathVariable Long id) {
       
       if (servicio.borrar(id)){
           return ResponseEntity.noContent().build();
       }
           return ResponseEntity.notFound().build();
       

   }

   @PutMapping("/incidencias/{id}")
   public ResponseEntity<Incidencia> actualizar(@PathVariable Long id, @RequestBody NuevaIncidencia valor) {
      return servicio.actualizar(id, valor)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
       
   }
}

