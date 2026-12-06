package ua.kpi.webcarcrm.user.service;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kpi.webcarcrm.common.exception.NotFoundException;
import ua.kpi.webcarcrm.user.dto.UpdateProfileRequest;
import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.model.Role;
import ua.kpi.webcarcrm.user.model.User;
import ua.kpi.webcarcrm.user.repository.UserRepository;

/** Default {@link UserService} backed by {@link UserRepository}. */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getById(Long id) {
        return UserMapper.toDto(findUser(id));
    }

    @Override
    @Transactional
    public UserDto updateProfile(Long id, UpdateProfileRequest request) {
        User user = findUser(id);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().trim());
        return UserMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, UserDto> getByIds(Collection<Long> ids) {
        return userRepository.findAllById(ids).stream()
                .map(UserMapper::toDto)
                .collect(Collectors.toMap(UserDto::id, Function.identity()));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
    }

    @Override
    @Transactional(readOnly = true)
    public long countClients() {
        return userRepository.countByRole(Role.CLIENT);
    }
}
