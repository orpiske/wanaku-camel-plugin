package ai.wanaku.camel.plugin;

import ai.wanaku.core.exchange.ToolInvokeReply;
import ai.wanaku.core.exchange.ToolInvokeRequest;
import ai.wanaku.core.exchange.ToolInvokerGrpc;
import io.grpc.stub.StreamObserver;
import java.util.List;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CamelTool extends ToolInvokerGrpc.ToolInvokerImplBase {
    private static final Logger LOG = LoggerFactory.getLogger(CamelTool.class);
    private final CamelContext camelContext;

    public CamelTool(CamelContext camelContext) {
        this.camelContext = camelContext;
    }

    @Override
    public void invokeTool(ToolInvokeRequest request, StreamObserver<ToolInvokeReply> responseObserver) {

        LOG.debug("About to publish to a Camel route");

        final String routeUri = request.getArgumentsMap().get("route");

        final ProducerTemplate producerTemplate = camelContext.createProducerTemplate();
        final Object o = producerTemplate.requestBody(routeUri, request.getBody());

        responseObserver.onNext(
                ToolInvokeReply.newBuilder()
                        .setIsError(false)
                        .addAllContent(List.of(o.toString())).build());

        responseObserver.onCompleted();
    }
}
