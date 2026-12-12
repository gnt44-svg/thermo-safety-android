import com.sovereign.thermosafety.HeatCalculator;
import com.sovereign.thermosafety.HeatCalculator.Level;
public class HeatTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        double[] values={30.9,31,32.9,33,34.9,35,37.9,38};
        Level[] levels={Level.BELOW,Level.INTEREST,Level.INTEREST,Level.CAUTION,Level.CAUTION,Level.WARNING,Level.WARNING,Level.DANGER};
        for(int i=0;i<values.length;i++)check(HeatCalculator.classify(values[i])==levels[i]);
        for(double[] pair:new double[][]{{19.9,50},{30,4.9},{30,100.1},{Double.NaN,50},{30,Double.POSITIVE_INFINITY}})check(HeatCalculator.calculate(pair[0],pair[1])==null);
        check(HeatCalculator.calculate(50,99).level!=Level.OUTSIDE);
        for(double[] pair:new double[][]{{50.1,50},{30,99.1},{30,100},{100,50}})check(HeatCalculator.calculate(pair[0],pair[1]).level==Level.OUTSIDE);
        if(args.length>0){for(int t=200;t<=500;t++)for(int h=5;h<=100;h++){var r=HeatCalculator.calculate(t/10.0,h);System.out.println(r.temperature+","+r.humidity+","+r.apparent+","+r.level.name());}}
        else System.out.println("Boundary and validation tests passed.");
    }
}
