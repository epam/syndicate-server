package team.syndicate.integration.model;

import java.util.Objects;

public class RabbitMqDynamicIntegration {
    private String name;
    private String connectionKey;
    private String syncQueue;
    private String asyncQueue;
    private String apiExchange;
    private int threadPoolSize; // if not null -> create custom executor

    public RabbitMqDynamicIntegration() {
    }

    public RabbitMqDynamicIntegration(String name, String connectionKey, String syncQueue,
                                      String asyncQueue, String apiExchange, int threadPoolSize) {
        this.name = name;
        this.connectionKey = connectionKey;
        this.syncQueue = syncQueue;
        this.asyncQueue = asyncQueue;
        this.apiExchange = apiExchange;
        this.threadPoolSize = threadPoolSize;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getConnectionKey() {
        return connectionKey;
    }

    public void setConnectionKey(String connectionKey) {
        this.connectionKey = connectionKey;
    }

    public String getSyncQueue() {
        return syncQueue;
    }

    public void setSyncQueue(String syncQueue) {
        this.syncQueue = syncQueue;
    }

    public String getAsyncQueue() {
        return asyncQueue;
    }

    public void setAsyncQueue(String asyncQueue) {
        this.asyncQueue = asyncQueue;
    }

    public String getApiExchange() {
        return apiExchange;
    }

    public void setApiExchange(String apiExchange) {
        this.apiExchange = apiExchange;
    }

    public int getThreadPoolSize() {
        return threadPoolSize;
    }

    public void setThreadPoolSize(int threadPoolSize) {
        this.threadPoolSize = threadPoolSize;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RabbitMqDynamicIntegration that = (RabbitMqDynamicIntegration) o;
        return threadPoolSize == that.threadPoolSize &&
                Objects.equals(name, that.name) &&
                Objects.equals(connectionKey, that.connectionKey) &&
                Objects.equals(syncQueue, that.syncQueue) &&
                Objects.equals(asyncQueue, that.asyncQueue) &&
                Objects.equals(apiExchange, that.apiExchange);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, connectionKey, syncQueue, asyncQueue, apiExchange, threadPoolSize);
    }

    @Override
    public String toString() {
        return "RabbitMqDynamicIntegration{" +
                "name='" + name + '\'' +
                ", connectionKey='" + connectionKey + '\'' +
                ", syncQueue='" + syncQueue + '\'' +
                ", asyncQueue='" + asyncQueue + '\'' +
                ", apiExchange='" + apiExchange + '\'' +
                ", threadPoolSize=" + threadPoolSize +
                '}';
    }
}
