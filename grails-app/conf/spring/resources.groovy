import java.time.Clock

beans = {
    relogio(Clock) { bean -> bean.factoryMethod = 'systemDefaultZone' }
}
