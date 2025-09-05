package crow.install.report.plugins.query.strategy;

import java.util.EnumMap;
import java.util.Map;

public class InstallMetricsStrategyContext {

    private static final Map<SurefireIndicatorStrategyType, SurefireReportParserStrategy> STRATEGY_MAP = new EnumMap<>(SurefireIndicatorStrategyType.class);

    static {
        STRATEGY_MAP.put(SurefireIndicatorStrategyType.TXT, new TxtReportParserStrategy());
        STRATEGY_MAP.put(SurefireIndicatorStrategyType.XML, new XmlReportParserStrategy());
    }

    public static SurefireReportParserStrategy apply(SurefireIndicatorStrategyType type) {
        return STRATEGY_MAP.get(type);
    }

}
