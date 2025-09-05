package crow.install.report.plugins.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
public abstract class AggregateRoot {

    public double rounding(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public double roundingRate(double value) {
        return BigDecimal.valueOf(value).multiply(BigDecimal.valueOf(100.00)).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
