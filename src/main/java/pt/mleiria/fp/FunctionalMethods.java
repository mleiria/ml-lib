package pt.mleiria.fp;

import java.util.function.Function;
import java.util.function.Predicate;

public class FunctionalMethods {

    static Function<Integer, Integer> square = x -> x * x;
    static Function<Integer, Integer> triple = x -> x * 3;

    static Function<Integer, Integer> compose(Function<Integer, Integer> f1, Function<Integer, Integer> f2) {
        return x -> f1.apply(f2.apply(x));
    }

    static Function<Integer, Function<Integer, Integer>> add = x -> y -> x + y;


    static Function<String, Predicate<String>> startsWithLetter =
            letter -> name -> name.startsWith(letter);



    public static void main(String[] args) {
        //System.out.println(compose(triple, square).apply(5));
        //System.out.println(add.apply(3).apply(4));

        System.out.println(startsWithLetter.apply("a").test("baaas"));
    }

    private static void test(Function<String, Predicate<String>> func){

    }

}
