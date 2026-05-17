import org.junit.platform.launcher.*;
import org.junit.platform.launcher.core.*;
import org.junit.platform.launcher.listeners.*;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import java.io.PrintWriter;
public class TestRunner {
    public static void main(String[] args) throws Exception {
        var launcher = LauncherFactory.create();
        var listener = new SummaryGeneratingListener();
        var req = LauncherDiscoveryRequestBuilder.request()
            .selectors(DiscoverySelectors.selectClasspathRoots(java.util.Set.of(java.nio.file.Path.of(args[0]))))
            .build();
        launcher.execute(req, listener);
        var summary = listener.getSummary();
        summary.printFailuresTo(new PrintWriter(System.out, true));
        System.out.println("Tests started: " + summary.getTestsStartedCount() 
            + ", failed: " + summary.getTestsFailedCount() 
            + ", succeeded: " + summary.getTestsSucceededCount());
        if (summary.getTestsFailedCount() > 0) System.exit(1);
    }
}