package com.sovereign.thermosafety;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class HeatCalculator {
    private HeatCalculator() {}
    public enum Level {
        BELOW("관심 기준 미만", "31℃ 미만", "작업환경 및 복사열 위험 별도 확인", 0xFF64748B, 0xFFF8FAFC),
        INTEREST("관심", "31℃ 이상 ~ 33℃ 미만", "냉방·통풍 및 온열질환 예방조치 확인", 0xFF005486, 0xFFEFF6FF),
        CAUTION("주의", "33℃ 이상 ~ 35℃ 미만", "작업시간대 조정 또는 옥외작업 단축 권고", 0xFF997000, 0xFFFFFBEB),
        WARNING("경고", "35℃ 이상 ~ 38℃ 미만", "무더위 시간대 옥외작업 중지 권고", 0xFFC2410C, 0xFFFFF7ED),
        DANGER("위험", "38℃ 이상", "긴급조치 작업 외 옥외작업 중지 권고", 0xFFC62828, 0xFFFFF1F2),
        OUTSIDE("검증 범위 초과", "기온 > 50℃ 또는 습도 > 99%", "산출식의 적용 범위를 초과했습니다. 고열 작업환경을 별도로 평가하세요.", 0xFFC2410C, 0xFFFFF7ED);
        public final String label, range, action;
        public final int tint, surface;
        Level(String label, String range, String action, int tint, int surface) {
            this.label=label; this.range=range; this.action=action; this.tint=tint; this.surface=surface;
        }
    }
    public static final class Result {
        public final double temperature, humidity, apparent;
        public final Level level;
        Result(double t,double h,double a,Level l) { temperature=t; humidity=h; apparent=a; level=l; }
    }
    public static double raw(double ta, double rh) {
        double tw=ta*Math.atan(0.151977*Math.sqrt(rh+8.313659))+Math.atan(ta+rh)-Math.atan(rh-1.67633)+0.00391838*Math.pow(rh,1.5)*Math.atan(0.023101*rh)-4.686035;
        return -0.2442+0.55399*tw+0.45535*ta-0.0022*tw*tw+0.00278*tw*ta+3.0;
    }
    public static Level classify(double at) {
        if(at>=38) return Level.DANGER;
        if(at>=35) return Level.WARNING;
        if(at>=33) return Level.CAUTION;
        if(at>=31) return Level.INTEREST;
        return Level.BELOW;
    }
    public static Result calculate(double t,double h) {
        if(!Double.isFinite(t)||!Double.isFinite(h)||t<20||h<5||h>100) return null;
        double raw=raw(t,h);
        if(!Double.isFinite(raw)) return null;
        double a=new BigDecimal(raw).setScale(1,RoundingMode.HALF_EVEN).doubleValue();
        return new Result(t,h,a,t>50||h>99?Level.OUTSIDE:classify(a));
    }
}
