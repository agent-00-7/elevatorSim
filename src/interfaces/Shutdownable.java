package interfaces;

public interface Shutdownable {

    void shutdown();

    boolean isShutdownRequested();
}
