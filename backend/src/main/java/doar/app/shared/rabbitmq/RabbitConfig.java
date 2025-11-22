package doar.app.shared.rabbitmq;

import doar.app.shared.exception.FcmSendException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import java.util.Collections;

@Configuration
public class RabbitConfig {

    public static final String QUEUE_EMAIL = "doar.app.queue.email";
    public static final String EXCHANGE_EMAIL = "doar.app.exchange.email";
    public static final String ROUTING_KEY_EMAIL = "doar.app.routing.email";
    public static final String QUEUE_EMAIL_DLX = "doar.app.queue.email.dlx";
    public static final String EXCHANGE_EMAIL_DLX = "doar.app.exchange.email.dlx";
    public static final String ROUTING_KEY_EMAIL_DLX = "doar.app.routing.email.dlx";

    public static final String QUEUE_FCM = "doar.app.queue.fcm";
    public static final String EXCHANGE_FCM = "doar.app.exchange.fcm";
    public static final String ROUTING_KEY_FCM = "doar.app.routing.fcm";
    public static final String QUEUE_FCM_DLX = "doar.app.queue.fcm.dlx";
    public static final String EXCHANGE_FCM_DLX = "doar.app.exchange.fcm.dlx";
    public static final String ROUTING_KEY_FCM_DLX = "doar.app.routing.fcm.dlx";


    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean(name = "emailListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory emailListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);

        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(1);
        factory.setPrefetchCount(1);

        RetryTemplate retryTemplate = getEmailRetryTemplate();

        factory.setAdviceChain(
                RetryInterceptorBuilder.stateless()
                        .retryOperations(retryTemplate)
                        .recoverer(new RejectAndDontRequeueRecoverer())
                        .build()
        );

        return factory;
    }

    @Bean(name = "fcmListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory fcmListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);

        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(5);
        factory.setPrefetchCount(5);

        RetryTemplate retryTemplate = getFcmRetryTemplate();

        factory.setAdviceChain(
                RetryInterceptorBuilder.stateless()
                        .retryOperations(retryTemplate)
                        .recoverer(new RejectAndDontRequeueRecoverer())
                        .build()
        );

        return factory;
    }

    private static RetryTemplate getEmailRetryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();

        // Retenta 3 vezes em caso de MailSendException
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy(
                3,
                Collections.singletonMap(org.springframework.mail.MailSendException.class, true),
                true
        );
        retryTemplate.setRetryPolicy(retryPolicy);

        // 2s, 4s, 8s
        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(2000);
        backOffPolicy.setMultiplier(2.0);
        backOffPolicy.setMaxInterval(10000);
        retryTemplate.setBackOffPolicy(backOffPolicy);
        return retryTemplate;
    }

    private static RetryTemplate getFcmRetryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();

        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy(
                3,
                Collections.singletonMap(FcmSendException.class, true),
                true
        );
        retryTemplate.setRetryPolicy(retryPolicy);

        // Backoff para FCM
        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(3000);
        backOffPolicy.setMultiplier(2.0);
        backOffPolicy.setMaxInterval(15000);
        retryTemplate.setBackOffPolicy(backOffPolicy);
        return retryTemplate;
    }

    @Bean
    public DirectExchange emailExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_EMAIL).durable(true).build();
    }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(QUEUE_EMAIL)
                .withArgument("x-dead-letter-exchange", EXCHANGE_EMAIL_DLX)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY_EMAIL_DLX)
                .build();
    }

    @Bean
    public Binding bindingEmail() {
        return BindingBuilder.bind(emailQueue()).to(emailExchange()).with(ROUTING_KEY_EMAIL);
    }

    @Bean
    public DirectExchange emailExchangeDlx() {
        return ExchangeBuilder.directExchange(EXCHANGE_EMAIL_DLX).durable(true).build();
    }

    @Bean
    public Queue emailQueueDlx() {
        return QueueBuilder.durable(QUEUE_EMAIL_DLX).build();
    }

    @Bean
    public Binding bindingEmailDlx() {
        return BindingBuilder.bind(emailQueueDlx()).to(emailExchangeDlx()).with(ROUTING_KEY_EMAIL_DLX);
    }

    //fcm
    @Bean
    public DirectExchange fcmExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_FCM).durable(true).build();
    }
    @Bean
    public Queue fcmQueue() {
        return QueueBuilder.durable(QUEUE_FCM)
                .withArgument("x-dead-letter-exchange", EXCHANGE_FCM_DLX)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY_FCM_DLX)
                .build();
    }
    @Bean
    public Binding bindingFcm() {
        return BindingBuilder.bind(fcmQueue()).to(fcmExchange()).with(ROUTING_KEY_FCM);
    }
    @Bean
    public DirectExchange fcmExchangeDlx() {
        return ExchangeBuilder.directExchange(EXCHANGE_FCM_DLX).durable(true).build();
    }
    @Bean
    public Queue fcmQueueDlx() {
        return QueueBuilder.durable(QUEUE_FCM_DLX).build();
    }
    @Bean
    public Binding bindingFcmDlx() {
        return BindingBuilder.bind(fcmQueueDlx()).to(fcmExchangeDlx()).with(ROUTING_KEY_FCM_DLX);
    }
}
