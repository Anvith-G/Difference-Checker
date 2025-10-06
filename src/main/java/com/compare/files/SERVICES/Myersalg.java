package com.compare.files.SERVICES;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

public final class Myersalg {

    public enum Op { EQUAL, DELETE, INSERT }

    public static final class Edit<T> {
        public final Op op;
        public final List<T> data;

        public Edit(Op op, List<T> data) {
            this.op = Objects.requireNonNull(op, "op");
            this.data = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(data, "data")));
        }

        @Override
        public String toString() {
            return op + ": " + data;
        }
    }

    public static <T> List<Edit<T>> diff(List<T> a, List<T> b) {
        return diff(a, b, Objects::equals);
    }

    public static <T> List<Edit<T>> diff(List<T> a, List<T> b, BiPredicate<T, T> equalizer) {
        Objects.requireNonNull(a, "a");
        Objects.requireNonNull(b, "b");
        Objects.requireNonNull(equalizer, "equalizer");

        final int N = a.size();
        final int M = b.size();
        final int max = N + M;

        // Save V snapshots per edit distance D for backtracking
        final List<int[]> trace = new ArrayList<>(max + 1);
        final int offset = max;
        int[] V = new int[2 * max + 1];

        int D;
        search:
        for (D = 0; D <= max; D++) {
            int[] Vd = V.clone();
            trace.add(Vd);
            for (int k = -D; k <= D; k += 2) {
                int x;
                if (k == -D || (k != D && V[offset + k - 1] < V[offset + k + 1])) {
                    // down: insertion (advance in b)
                    x = V[offset + k + 1];
                } else {
                    // right: deletion (advance in a)
                    x = V[offset + k - 1] + 1;
                }
                int y = x - k;

                // snake: consume equal elements
                while (x < N && y < M && equalizer.test(a.get(x), b.get(y))) {
                    x++; y++;
                }
                V[offset + k] = x;

                if (x >= N && y >= M) {
                    break search; // reached end
                }
            }
        }

        // Backtrack
        List<Edit<T>> rev = new ArrayList<>();
        int x = N, y = M;

        for (int d = trace.size() - 1; d >= 0; d--) {
            int[] Vd = trace.get(d);
            int k = x - y;

            int prevK;
            boolean down; // true if insertion
            if (k == -d || (k != d && Vd[offset + k - 1] < Vd[offset + k + 1])) {
                prevK = k + 1;
                down = true;
            } else {
                prevK = k - 1;
                down = false;
            }

            int prevX = Vd[offset + prevK];
            int prevY = prevX - prevK;

            // walk back snake (equals)
            while (x > prevX && y > prevY) {
                x--; y--;
                rev.add(new Edit<>(Op.EQUAL, Collections.singletonList(a.get(x))));
            }

            if (d == 0) break;

            if (down) {
                // insertion from b at prevY
                rev.add(new Edit<>(Op.INSERT, Collections.singletonList(b.get(prevY))));
                x = prevX; y = prevY;
            } else {
                // deletion from a at prevX
                rev.add(new Edit<>(Op.DELETE, Collections.singletonList(a.get(prevX))));
                x = prevX; y = prevY;
            }
        }

        // Reverse and coalesce adjacent same-op edits
        List<Edit<T>> out = new ArrayList<>();
        for (int i = rev.size() - 1; i >= 0; i--) {
            Edit<T> e = rev.get(i);
            if (!out.isEmpty()) {
                Edit<T> last = out.get(out.size() - 1);
                if (last.op == e.op) {
                    List<T> merged = new ArrayList<>(last.data.size() + e.data.size());
                    merged.addAll(last.data);
                    merged.addAll(e.data);
                    out.set(out.size() - 1, new Edit<>(last.op, merged));
                    continue;
                }
            }
            out.add(e);
        }
        return out;
    }

    private Myersalg() { /* utility class */ }
}
