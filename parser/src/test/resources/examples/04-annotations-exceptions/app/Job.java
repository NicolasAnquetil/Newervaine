package app;

public class Job {
    @Retry(times = 3)
    public synchronized void run() throws JobException {
        try {
            work();
        } catch (IllegalStateException e) {
            throw new JobException();
        }
    }

    void work() { }
}

class JobException extends Exception {
    JobException() { }
}
