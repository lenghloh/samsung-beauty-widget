package io.github.lenghloh.beautywidget;

final class Versions {
    private static int[] parts(String value) {
        if (!value.matches("[0-9]{1,9}\\.[0-9]{1,9}\\.[0-9]{1,9}"))
            throw new IllegalArgumentException("Expected major.minor.patch");
        String[] numbers = value.split("\\.");
        return new int[]{Integer.parseInt(numbers[0]), Integer.parseInt(numbers[1]),
                         Integer.parseInt(numbers[2])};
    }

    static boolean newer(String tag, String installed) {
        if (!tag.startsWith("v")) throw new IllegalArgumentException("Missing tag prefix");
        int[] remote = parts(tag.substring(1)), local = parts(installed);
        for (int i = 0; i < remote.length; i++) {
            if (remote[i] != local[i]) return remote[i] > local[i];
        }
        return false;
    }
}
