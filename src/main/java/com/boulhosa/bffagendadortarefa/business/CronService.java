package com.boulhosa.bffagendadortarefa.business;

import com.boulhosa.bffagendadortarefa.business.dto.in.LoginRequestDto;
import com.boulhosa.bffagendadortarefa.business.dto.out.TarefaDTOResponse;
import com.boulhosa.bffagendadortarefa.infrastructure.enums.StatusNotificacaoEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CronService {

    private final TarefaService tarefaService;
    private final EmailService emailService;
    private final UsuarioServise usuarioServise;

    @Value("${usuario.email}")
    private String email;

    @Value("${usuario.senha}")
    private String senha;

    @Scheduled(cron = "${cron.horario}") // Executa a cada 5 minutos
    public void buscaTarefasProximaHora(){
        String token = login(converteLoginRequestDto());
        LocalDateTime horaAtual = LocalDateTime.now();// Aqui to pegando a hora atual.
        LocalDateTime horaFutura = LocalDateTime.now().plusHours(1);// Aqui to pegando a hora atual e add 1 hora, se é 12:00, vai pegar 13:00.

       List<TarefaDTOResponse> listaDeTarefas = tarefaService.buscaTarefaAgendadaPorPeriodo(horaAtual, horaFutura, token);

       listaDeTarefas.forEach(tarefa -> {
           emailService.enviarEmail(tarefa);
           tarefaService.alteraStatus(StatusNotificacaoEnum.NOTIFICADO, tarefa.getId(), token);
       });
    }

    public String login(LoginRequestDto loginRequestDto){

        return usuarioServise.loginUsuario(loginRequestDto);

    }

    public LoginRequestDto converteLoginRequestDto(){

        return LoginRequestDto.builder()
                .email(email)
                .senha(senha)
                .build();
    }
}
