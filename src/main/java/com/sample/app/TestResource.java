package com.sample.app;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;

@Path("/test")
public class TestResource {

	@GET
	@Path("/oom")
	public Response triggerOOM() {

		try {

			int size = 2 * (int) Math.pow(10, 9);
			List<Double> doubles = new ArrayList<Double>(size);
			doubles.add(0, new Double(1337));

			List<Double> doubles2 = new ArrayList<Double>(size);
			doubles2.add(0, new Double(1337));
			return Response.ok().entity(doubles.get(0) + doubles2.get(0)).build();
		} catch (Exception e) {
			return Response.ok().entity(e.getMessage()).build();
		}

	}

	@GET
	@Path("/oom_native")
	public Response triggerOOM_native(@Context ServletContext servlet) {

		try {

			InputStream resourceStream = servlet.getResourceAsStream("/WEB-INF/bin/simpleOOM");

			File file = new File("/tmp/simpleOOM");
			if (!file.exists()) {
				file.createNewFile();
			}
			Files.copy(resourceStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);

			try {
				Files.setPosixFilePermissions(file.toPath(), PosixFilePermissions.fromString("rwxrwxrwx"));
			} catch (Exception e) {
				return Response.ok().entity(e.getMessage()).build();
			}
			Process p = Runtime.getRuntime().exec("/tmp/simpleOOM");
			int exitCode = p.waitFor();
			return Response.ok().entity("Exit code: " + exitCode).build();

		} catch (Exception e) {
			return Response.ok().entity(e.getMessage()).build();
		}

	}

	@GET
	@Path("/ephemeral")
	public Response exceedEphemeralStorage() {

		try {
			Process p = Runtime.getRuntime().exec("dd if=/dev/zero of=/tmp/out.bin bs=1M count=2048");
			int exitCode = p.waitFor();
			return Response.ok().entity("Exit code: " + exitCode).build();

		} catch (Exception e) {
			return Response.ok().entity(e.getMessage()).build();
		}

	}

	@Path("/exit")
	public Response simulateError(@QueryParam("exitCode") Integer exitCode) {
		if (exitCode == null || exitCode == 0) {
			Runtime.getRuntime().halt(0);
		} else {
			Runtime.getRuntime().halt(exitCode);
		}
		return Response.ok().build();

	}
}
