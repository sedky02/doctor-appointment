import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "reserving an unknown slot returns not found"
    request {
        method PUT()
        url "/internal/slots/999/reserve"
    }
    response {
        status NOT_FOUND()
        headers {
            contentType applicationJson()
        }
        body(error: "Slot 999 not found")
    }
}
