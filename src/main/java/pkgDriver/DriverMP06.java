package pkgDriver;

import pkgSlRenderEngine.SlAOSRenderer;
import pkgSlUtils.SlGoLArray;

// <generated code>
public class DriverMP06 {

    public static void main(final String[] args) {
        GoLArrayDemo();

        final SlAOSRenderer currentScene =
                new SlAOSRenderer();

        currentScene.render();
    } // public static void main(final String[] args)

    private static void GoLArrayDemo() {
        final SlGoLArray myGoLArray =
                new SlGoLArray();

        myGoLArray.loadFile("gol_input_1.txt");

        myGoLArray.printArray(
                "GoLArray from gol_input_1.txt:"
        );

        myGoLArray.onTickUpdate();

        myGoLArray.printArray(
                "GoLArray from gol_input_1.txt AFTER ::onTickUpdate():"
        );
    } // private static void GoLArrayDemo()

} // public class DriverMP06
// </generated code>