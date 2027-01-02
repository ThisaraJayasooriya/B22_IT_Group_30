package com.itqa.steps.api.users;

import com.itqa.utils.UserTestState;
import io.cucumber.java.After;

/**
 * Restores any client account statuses changed during @m04 scenarios and logs out
 * the temporary Admin API token without modifying the shared Hooks class.
 */
public final class UserCleanupHooks {
    private final UserTestState state;

    public UserCleanupHooks(UserTestState state) {
        this.state = state;
    }

    @After(value = "@m04", order = 50)
    public void cleanup() {
        state.restoreStatusesAndLogout();
    }
}
