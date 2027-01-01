package dev.dango.event;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 轻量同步事件总线。监听按事件的具体类注册，派发时会沿着父类链查找，
 * 因此可以监听基类（例如所有 {@link dev.dango.event.events.DangoEvent} 的子类）。
 *
 * <p>回调在触发线程上同步执行，模块请保持回调轻量；涉及游戏状态的操作应放在客户端线程。</p>
 */
public final class EventBus {
    private final Map<Class<?>, List<Consumer<Object>>> listeners = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <E> Subscription subscribe(Class<E> type, Consumer<? super E> listener) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(listener, "listener");
        List<Consumer<Object>> list = listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>());
        Consumer<Object> casted = (Consumer<Object>) listener;
        list.add(casted);
        return new Subscription(() -> {
            List<Consumer<Object>> current = listeners.get(type);
            if (current != null) current.remove(casted);
        });
    }

    /**
     * 派发事件并原样返回，方便链式使用。
     */
    @SuppressWarnings("unchecked")
    public <E> E post(E event) {
        Objects.requireNonNull(event, "event");
        for (Class<?> c = event.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            List<Consumer<Object>> list = listeners.get(c);
            if (list == null) continue;
            for (Consumer<Object> listener : list) {
                listener.accept(event);
            }
        }
        return event;
    }

    public boolean hasListeners(Class<?> type) {
        List<Consumer<Object>> list = listeners.get(type);
        return list != null && !list.isEmpty();
    }

    public void clear() {
        listeners.clear();
    }

    /** 订阅句柄，取消后不再接收事件；重复取消是安全的。 */
    public static final class Subscription {
        private Runnable onCancel;

        Subscription(Runnable onCancel) {
            this.onCancel = onCancel;
        }

        public void cancel() {
            Runnable r = onCancel;
            onCancel = null;
            if (r != null) r.run();
        }
    }
}
