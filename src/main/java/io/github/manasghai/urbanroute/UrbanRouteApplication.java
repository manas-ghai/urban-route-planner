package io.github.manasghai.urbanroute;

import io.github.manasghai.urbanroute.algorithm.RoutePlanner;
import io.github.manasghai.urbanroute.graph.TransitNetwork;
import io.github.manasghai.urbanroute.io.NetworkCsvLoader;
import io.github.manasghai.urbanroute.io.NetworkFormatException;
import io.github.manasghai.urbanroute.io.SampleNetwork;
import io.github.manasghai.urbanroute.model.RoutePreference;
import io.github.manasghai.urbanroute.model.RouteResult;
import io.github.manasghai.urbanroute.model.Stop;
import io.github.manasghai.urbanroute.search.StopNameIndex;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/** Command-line entry point for the bundled sample transit network. */
public final class UrbanRouteApplication {
    private static final int DEFAULT_SUGGESTION_LIMIT = 5;

    private final PrintStream out;
    private final PrintStream error;

    private record Invocation(TransitNetwork network, String[] commandArguments) {
        private Invocation {
            Objects.requireNonNull(network, "network");
            commandArguments = commandArguments.clone();
        }
    }

    public UrbanRouteApplication(PrintStream out, PrintStream error) {
        this.out = Objects.requireNonNull(out, "out");
        this.error = Objects.requireNonNull(error, "error");
    }

    public static void main(String[] args) {
        int status = new UrbanRouteApplication(System.out, System.err).run(args);
        if (status != 0) {
            System.exit(status);
        }
    }

    /** Executes a command and returns a process-style status code. */
    public int run(String... args) {
        Objects.requireNonNull(args, "args");
        try {
            Invocation invocation = parseInvocation(args);
            TransitNetwork network = invocation.network();
            String[] commandArguments = invocation.commandArguments();
            RoutePlanner planner = new RoutePlanner(network);
            StopNameIndex stopIndex = StopNameIndex.from(network.stops());

            if (commandArguments.length == 0
                    || commandArguments[0].equalsIgnoreCase("demo")) {
                return runDemo(planner);
            }

            return switch (commandArguments[0].toLowerCase(Locale.ROOT)) {
                case "route" -> runRoute(commandArguments, planner);
                case "suggest" -> runSuggestion(commandArguments, stopIndex);
                case "stats" -> runStats(commandArguments, network);
                case "help", "--help", "-h" -> {
                    printUsage(out);
                    yield 0;
                }
                default -> fail("Unknown command: " + commandArguments[0]);
            };
        } catch (IOException exception) {
            return fail("Could not read network files: " + exception.getMessage());
        } catch (IllegalArgumentException | NetworkFormatException exception) {
            return fail(exception.getMessage());
        }
    }

    private Invocation parseInvocation(String[] args) throws IOException {
        if (args.length == 0 || !args[0].equals("--network")) {
            return new Invocation(SampleNetwork.load(), args);
        }
        if (args.length < 4) {
            throw new IllegalArgumentException(
                    "Usage: --network <stops.csv> <connections.csv> <command> [arguments]");
        }

        TransitNetwork network = new NetworkCsvLoader().load(
                Path.of(args[1]), Path.of(args[2]));
        return new Invocation(network, Arrays.copyOfRange(args, 3, args.length));
    }

    private int runDemo(RoutePlanner planner) {
        out.println("Urban Route Planner demonstration");
        out.println();

        RouteResult fastest = planner.findRoute("HBR", "TEC", RoutePreference.FASTEST)
                .orElseThrow();
        printRoute(fastest);
        out.println();

        RouteResult fewestStops = planner
                .findRoute("HBR", "TEC", RoutePreference.FEWEST_STOPS)
                .orElseThrow();
        printRoute(fewestStops);
        return 0;
    }

    private int runRoute(String[] args, RoutePlanner planner) {
        if (args.length != 4) {
            return fail("Usage: route <from-id> <to-id> <fastest|fewest-stops>");
        }

        RoutePreference preference = RoutePreference.parse(args[3]);
        Optional<RouteResult> route = planner.findRoute(args[1], args[2], preference);
        if (route.isEmpty()) {
            out.println("No route connects " + args[1] + " to " + args[2] + '.');
            return 2;
        }
        printRoute(route.get());
        return 0;
    }

    private int runSuggestion(String[] args, StopNameIndex stopIndex) {
        if (args.length < 2 || args.length > 3) {
            return fail("Usage: suggest <name-prefix> [limit]");
        }

        int limit = args.length == 3 ? Integer.parseInt(args[2]) : DEFAULT_SUGGESTION_LIMIT;
        List<Stop> suggestions = stopIndex.suggest(args[1], limit);
        if (suggestions.isEmpty()) {
            out.println("No stops begin with: " + args[1]);
            return 0;
        }
        suggestions.forEach(stop -> out.printf("[%s] %s%n", stop.id(), stop.name()));
        return 0;
    }

    private int runStats(String[] args, TransitNetwork network) {
        if (args.length != 1) {
            return fail("Usage: stats");
        }
        out.println("Stops: " + network.stopCount());
        out.println("Directed connections: " + network.connectionCount());
        return 0;
    }

    private void printRoute(RouteResult route) {
        out.println(route.preference().displayName() + " route");
        out.println(route.formattedPath());
        out.println("Travel time: " + route.totalMinutes() + " minutes");
        out.println("Connections: " + route.connectionCount());
    }

    private int fail(String message) {
        error.println("Error: " + message);
        error.println("Run with 'help' to see the available commands.");
        return 1;
    }

    private static void printUsage(PrintStream destination) {
        destination.println("Urban Route Planner");
        destination.println("Commands:");
        destination.println("  demo");
        destination.println("  stats");
        destination.println("  route <from-id> <to-id> <fastest|fewest-stops>");
        destination.println("  suggest <name-prefix> [limit]");
        destination.println("  help");
        destination.println();
        destination.println("Use custom data:");
        destination.println("  --network <stops.csv> <connections.csv> <command> [arguments]");
    }
}
