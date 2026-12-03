package pkgSlUtils;

// <generated code>
public class SlTimeMP {

    private static final long TIME_STARTED = System.nanoTime();

    public static float getTime() {
        return (float) ((System.nanoTime() - TIME_STARTED) * 1E-9);
    } // public static float getTime()

    public static boolean sleepOut(final int milliSec) {
        boolean retVal = true;

        try {
            Thread.sleep(milliSec);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            retVal = false;
        }

        return retVal;
    } // public static boolean sleepOut(final int milliSec)

} // public class SlTimeMP
// </generated code>