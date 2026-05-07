package domain.status;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import domain.character.Character;
import domain.world.World;

/**
 * Holds the active statuses on a single Character. The container ticks all
 * statuses, removes expired ones, and lets systems query for specific types.
 */
public class StatusContainer {

    private final List<Status> statuses = new ArrayList<>();

    public void add(Status status) {
        statuses.add(status);
    }

    /**
     * Ticks every status, then removes any that report expired.
     * Safe against statuses removing themselves; for statuses that mutate
     * the wider world (e.g. removing the owner from the enemies list), that
     * mutation should go through World.removeEntity, not direct list edits.
     */
    public void tickAll(double deltaTime, Character owner, World world) {
        Iterator<Status> it = statuses.iterator();
        while (it.hasNext()) {
            Status s = it.next();
            s.tick(deltaTime, owner, world);
            if (s.isExpired()) {
                s.onExpire(owner, world);
                it.remove();
            }
        }
    }

    /**
     * Returns the first status of the given type, if present.
     * Use this when you need to read the status's data, not just check existence.
     */
    @SuppressWarnings("unchecked")
    public <T extends Status> Optional<T> getStatus(Class<T> type) {
        for (Status s : statuses) {
            if (type.isInstance(s)) {
                return Optional.of((T) s);
            }
        }
        return Optional.empty();
    }

    public boolean hasStatus(Class<? extends Status> type) {
        return getStatus(type).isPresent();
    }
}