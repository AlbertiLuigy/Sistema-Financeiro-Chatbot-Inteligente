package com.chatbot.financeiro.user;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chatbot.financeiro.exception.RecursoNaoEncontradoException;

@Service 
public class UserService {
    
   private final UserRepository userRepository;
   private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse cadastrar(UserCreateRequest request) {
        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("O e-mail é obrigatório.");
        }
        if (request.documento() == null || request.documento().isBlank()) {
            throw new IllegalArgumentException("O documento (CPF/CNPJ) é obrigatório.");
        }
        if (request.senha() == null || request.senha().isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória.");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        if (userRepository.existsByDocumento(request.documento())) {
            throw new IllegalArgumentException("Documento (CPF/CNPJ) já cadastrado.");
        }

        User user = new User();
        user.setTipoPessoa(request.tipoPessoa());
        user.setNomeOuRazao(request.nomeOuRazao());
        user.setDocumento(request.documento());
        user.setDataNascimento(request.dataNascimento());
        user.setEmail(request.email());
        user.setSenhaHash(passwordEncoder.encode(request.senha()));
        user.setRendaOuFaturamento(request.rendaOuFaturamento());
        user.setCep(request.cep());
        user.setAtivo(true);

        User salvo = userRepository.save(user);
        return UserResponse.fromEntity(salvo);
    }

    public List<UserResponse> listarTodos() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    public User buscarEntidadePorId(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Utilizador não encontrado com ID: " + id));
    }

    public UserResponse buscarPorId(Integer id) {
        return UserResponse.fromEntity(buscarEntidadePorId(id));
    }

    public void desativar(Integer id) {
        User user = buscarEntidadePorId(id);
        user.setAtivo(false);
        userRepository.save(user);
    }

    public UserResponse atualizar(Integer id, UserUpdateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Os dados para atualização são obrigatórios.");
        }

        User user = buscarEntidadePorId(id);

        TipoPessoa tipoFinal = request.tipoPessoa() != null ? request.tipoPessoa() : user.getTipoPessoa();
        if (tipoFinal == null) {
            throw new IllegalArgumentException("O tipo de pessoa (PF ou PJ) é obrigatório.");
        }

        if (request.nomeOuRazao() != null) {
            if (request.nomeOuRazao().isBlank()) {
                throw new IllegalArgumentException("O nome ou razão social não pode ficar em branco.");
            }
            user.setNomeOuRazao(request.nomeOuRazao().trim());
        }

        if (request.email() != null) {
            String novoEmail = request.email().trim();
            if (novoEmail.isBlank()) {
                throw new IllegalArgumentException("O e-mail não pode ficar em branco.");
            }
            if (!novoEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(novoEmail)) {
                throw new IllegalArgumentException("E-mail já cadastrado.");
            }
            user.setEmail(novoEmail);
        }

        if (request.documento() != null) {
            String novoDocumento = request.documento().trim();
            if (novoDocumento.isBlank()) {
                throw new IllegalArgumentException("O documento (CPF/CNPJ) não pode ficar em branco.");
            }
            if (!novoDocumento.equals(user.getDocumento()) && userRepository.existsByDocumento(novoDocumento)) {
                throw new IllegalArgumentException("Documento (CPF/CNPJ) já cadastrado.");
            }
            user.setDocumento(novoDocumento);
        }

        // Regras específicas de PF e PJ
        if (tipoFinal == TipoPessoa.PF) {
            LocalDate nascimentoFinal = request.dataNascimento() != null
                    ? request.dataNascimento()
                    : user.getDataNascimento();
            if (nascimentoFinal == null) {
                throw new IllegalArgumentException("A data de nascimento é obrigatória para Pessoa Física (PF).");
            }
            user.setDataNascimento(nascimentoFinal);
        } else {
            // Para PJ, limpa data de nascimento se houver conversão de PF -> PJ ou se não se aplicar
            user.setDataNascimento(null);
        }
        user.setTipoPessoa(tipoFinal);

        if (request.senha() != null && !request.senha().isBlank()) {
            user.setSenhaHash(passwordEncoder.encode(request.senha()));
        }

        if (request.rendaOuFaturamento() != null) {
            if (request.rendaOuFaturamento().signum() < 0) {
                throw new IllegalArgumentException("A renda ou faturamento não pode ser negativa.");
            }
            user.setRendaOuFaturamento(request.rendaOuFaturamento());
        }

        if (request.cep() != null) {
            user.setCep(request.cep().isBlank() ? null : request.cep().trim());
        }

        if (request.ativo() != null) {
            user.setAtivo(request.ativo());
        }

        User salvo = userRepository.save(user);
        return UserResponse.fromEntity(salvo);
    }
}
