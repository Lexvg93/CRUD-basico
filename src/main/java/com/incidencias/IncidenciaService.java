package com.incidencias;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncidenciaService {
   
   private static final TipoEstado ESTADO_INICIAL = TipoEstado.ABIERTA;
   
   private final IncidenciaRepository incidenciaRepositorio;

   public IncidenciaService(IncidenciaRepository incidenciaRepositorio){
       this.incidenciaRepositorio = incidenciaRepositorio;
      
   }

   public List<Incidencia> listar() {
       //el sort dentro de findAll hace que la ordenacion se haga en postgreSql y no en java
       return incidenciaRepositorio.findAll(Sort.by("id")).stream()                    
                    .map(this::aIncidencia)
                    .toList();
   }

   //Optional se usa para devolver objeto vacio en caso de que no haya valor y evitamos devolver null
   public Optional<Incidencia> buscarPorId(Long id){
       return incidenciaRepositorio.findById(id).map(this::aIncidencia);
                
   }

   @Transactional
   public Incidencia crear(NuevaIncidencia datos){
       TipoEstado estado = datos.estado() != null ? datos.estado() : ESTADO_INICIAL;
       IncidenciaEntity creada = incidenciaRepositorio.save(new IncidenciaEntity(datos.titulo(),estado));
       return aIncidencia(creada); 
       
   }

   @Transactional
   public Optional<Incidencia> actualizar(Long id, NuevaIncidencia datos){
       Optional<IncidenciaEntity>encontrado = incidenciaRepositorio.findById(id);
       if(encontrado.isEmpty()){
           return Optional.empty();
       }
       IncidenciaEntity incidenciaE = encontrado.get();
       incidenciaE.setTitulo(datos.titulo());
       incidenciaE.setEstado(datos.estado() != null ? datos.estado() : incidenciaE.getEstado());
       return Optional.of(aIncidencia(incidenciaE));
   }

   @Transactional
   public boolean borrar(Long id) { 
       if(!incidenciaRepositorio.existsById(id)){
           return false;
       }
       incidenciaRepositorio.deleteById(id);
       return true;
   }

   private Incidencia aIncidencia(IncidenciaEntity e){
       return new Incidencia(e.getId(), e.getTitulo(), e.getEstado());
   }

}
