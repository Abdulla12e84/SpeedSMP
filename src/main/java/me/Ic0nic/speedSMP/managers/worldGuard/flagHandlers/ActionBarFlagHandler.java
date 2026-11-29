package me.Ic0nic.speedSMP.managers.worldGuard.flagHandlers;

import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.session.Session;
import com.sk89q.worldguard.session.handler.Handler;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.managers.worldGuard.WorldGuardManager;

public class ActionBarFlagHandler extends AbstractFlagHandler {
    protected ActionBarFlagHandler(Session session, StateFlag flag) {
        super(session, flag);

    }



    public static final class Factory extends Handler.Factory<ActionBarFlagHandler> {
        private final StateFlag flag;

        public Factory(StateFlag flag) {
            this.flag = flag;
        }

        @Override
        public ActionBarFlagHandler create(Session session) {
            return new ActionBarFlagHandler(session, flag);


        }
    }


    /**
     * method runs when a flag value is changed
     * @param playerAbilityState
     * @param value
     */
    @Override
    protected void onChange(PlayerAbilityState playerAbilityState, boolean value) {
        playerAbilityState.changeFlag(WorldGuardManager.Flag.ACTIONBAR, value);
    }
}
