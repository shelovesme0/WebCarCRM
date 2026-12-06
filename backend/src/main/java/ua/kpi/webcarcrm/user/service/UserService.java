package ua.kpi.webcarcrm.user.service;

import java.util.Collection;
import java.util.Map;

import ua.kpi.webcarcrm.user.dto.UpdateProfileRequest;
import ua.kpi.webcarcrm.user.dto.UserDto;

/** Public API of the user module, also used by other modules to look users up. */
public interface UserService {

    /**
     * Finds a user by id.
     *
     * @param id user id
     * @return the user
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if no such user exists
     */
    UserDto getById(Long id);

    /**
     * Updates the editable profile fields of a user (FR-4).
     *
     * @param id      user id (the caller)
     * @param request new values
     * @return the updated user
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if no such user exists
     */
    UserDto updateProfile(Long id, UpdateProfileRequest request);

    /**
     * Looks up several users at once, e.g. the clients of a page of requests. Unknown ids are skipped.
     *
     * @param ids user ids
     * @return users keyed by id
     */
    Map<Long, UserDto> getByIds(Collection<Long> ids);

    /** Number of registered clients (managers are not counted); used by the statistics module. */
    long countClients();
}
