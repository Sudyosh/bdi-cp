package th.or.bdi.fund.util;

import lombok.extern.slf4j.Slf4j;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;

@Slf4j
public class ThaiCharWalker {

    private static NumberFormat formatter = new DecimalFormat("#,###,###,###.##");

    private static final Map<Character, Character> ThaiNumberChars = Map.of(
            '0', '๐',
            '1', '๑',
            '2', '๒',
            '3', '๓',
            '4', '๔',
            '5', '๕',
            '6', '๖',
            '7', '๗',
            '8', '๘',
            '9', '๙');

    private static final Function<Integer, Boolean> checkThreshold = strLen -> strLen > 5;

    private static final String currentThaiYearAsThaiStr = toThaiNumberString(LocalDate.now().getYear());

    public static String toThaiNumberString(long number) {
        String numberString = String.valueOf(number);
        return toThaiNumberString(numberString);
    }

    public static String toThaiNumberString(String numberString) {
        if (numberString == null) {
            return "";
        }
        if (checkThreshold.apply(numberString.length())) {
            int avgLen = numberString.length() / 2;
            return fastInterLoopSlideChars(avgLen, numberString, ThaiNumberChars);
        }
        return normTransformChars(numberString, ThaiNumberChars);
    }

    public static String toThaiPhone(String telephone) {
        StringBuilder builder = new StringBuilder(telephone);
        builder.insert(2, "-");
        builder.insert(8, "-");
        return toThaiNumberString(builder.toString());
    }

    public static String toThatNumberWithFormat(float number) {
        var temp = formatter.format(number);
        return toThaiNumberString(temp);
    }

    private static String fastInterLoopSlideChars(int middle, final String ref, Map<Character, Character> refCharMap) {
        char[] chars = ref.toCharArray();
        int charsLen = chars.length - 1;
        for (int i = 0; i <= middle; i++) {
            int rightCompute = charsLen - i;
            if (rightCompute > middle) {
                chars[rightCompute] = refCharMap.getOrDefault(chars[rightCompute], chars[rightCompute]);
            }
            chars[i] = refCharMap.getOrDefault(chars[i], chars[i]);
        }
        return String.valueOf(chars);
    }

    private static String normTransformChars(String ref, Map<Character, Character> refCharMap) {
        char[] chars = ref.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            chars[i] = refCharMap.getOrDefault(chars[i], chars[i]);
        }
        return String.valueOf(chars);
    }

    public static void main(String[] args) {
        log.info("start");
        log.info(toThaiNumberString(521512230));
        log.info(toThaiNumberString("021235678"));
        log.info(toThaiNumberString("15 มกราคา 2568"));
        log.info("end");
    }

}
