package com.ef.adapters.in.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.ef.domain.model.BlockedAddress;

class BlockedAddressProcessorTest {

	@Test
	void stampsDescriptionAndBlockDate() throws Exception {
		BlockedAddressProcessor processor = new BlockedAddressProcessor();
		ReflectionTestUtils.setField(processor, "threshold", "100");
		ReflectionTestUtils.setField(processor, "duration", "hourly");

		BlockedAddress first = new BlockedAddress();
		first.setAddressIp("192.168.1.10");
		first.setThreshold(150);

		BlockedAddress processed = processor.process(first);

		assertEquals("Ip address: 192.168.1.10 blocked for exceeding the limit of 100 hourly accesses",
				processed.getDescription());
		assertNotNull(processed.getDtBlock());
	}

	@Test
	void blockDateIsSetOncePerStep() throws Exception {
		BlockedAddressProcessor processor = new BlockedAddressProcessor();
		ReflectionTestUtils.setField(processor, "threshold", "100");
		ReflectionTestUtils.setField(processor, "duration", "daily");

		BlockedAddress first = new BlockedAddress();
		first.setAddressIp("192.168.1.10");
		BlockedAddress second = new BlockedAddress();
		second.setAddressIp("192.168.1.20");

		assertEquals(processor.process(first).getDtBlock(), processor.process(second).getDtBlock());
	}

}
