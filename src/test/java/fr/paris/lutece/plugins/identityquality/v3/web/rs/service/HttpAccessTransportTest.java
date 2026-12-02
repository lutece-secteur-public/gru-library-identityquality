/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.identityquality.v3.web.rs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.ResponseDto;
import fr.paris.lutece.plugins.identitystore.web.exception.IdentityStoreException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

/**
 * Tests of {@link HttpAccessTransport} against a local HTTP server: the mapping of a response to the expected DTO, the
 * conversion of an error response into that DTO, and the server errors.
 */
public class HttpAccessTransportTest
{
    private static final String STATUS_OK = "{\"status\":{\"http_code\":200,\"status\":\"SUCCESS\",\"message\":\"done\"}}";
    private static final String STATUS_ERROR = "{\"status\":{\"http_code\":404,\"status\":\"NOT_FOUND\",\"message\":\"no identity\"}}";
    // The status of an error, with a "count" field that the expected DTO cannot read as an integer
    private static final String ERROR_UNREADABLE_AS_DTO = "{\"count\":\"not a number\",\"status\":{\"http_code\":404,\"status\":\"NOT_FOUND\",\"message\":\"no identity\"}}";

    private MockWebServer _server;
    private HttpAccessTransport _transport;
    private ObjectMapper _mapper;

    /**
     * A response DTO with a field of its own, as the DTOs of the identity store API have.
     */
    public static class CountResponse extends ResponseDto
    {
        private int _nCount;

        public int getCount( )
        {
            return _nCount;
        }

        public void setCount( final int nCount )
        {
            _nCount = nCount;
        }
    }

    @BeforeEach
    public void setUp( ) throws IOException
    {
        _server = new MockWebServer( );
        _server.start( );
        _transport = new HttpAccessTransport( );
        _transport.setApiEndPointUrl( _server.url( "/" ).toString( ) );
        _mapper = new ObjectMapper( );
        _mapper.disable( DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES );
    }

    @AfterEach
    public void tearDown( ) throws IOException
    {
        _server.shutdown( );
    }

    private static MockResponse json( final int nCode, final String strBody )
    {
        return new MockResponse( ).setResponseCode( nCode ).setHeader( "Content-Type", "application/json" ).setBody( strBody );
    }

    @Test
    public void testPostJsonMapsTheResponse( ) throws Exception
    {
        _server.enqueue( json( 200, "{\"count\":3," + STATUS_OK.substring( 1 ) ) );

        final CountResponse response = _transport.doPostJSON( _server.url( "/suspicious" ).toString( ), new HashMap<>( ), new HashMap<>( ),
                Map.of( "key", "value" ), CountResponse.class, _mapper );

        assertNotNull( response, "a response is expected" );
        assertEquals( 3, response.getCount( ), "the DTO field must be read" );
        assertEquals( 200, response.getStatus( ).getHttpCode( ), "the status must be read" );

        final RecordedRequest request = _server.takeRequest( );
        assertEquals( "POST", request.getMethod( ), "the request must be a POST" );
        assertEquals( "{\"key\":\"value\"}", request.getBody( ).readUtf8( ), "the body must be the JSON of the request object" );
        assertEquals( "application/json", request.getHeader( "Accept" ), "the request must ask for JSON" );
    }

    @Test
    public void testClientErrorKeepsItsStatus( ) throws Exception
    {
        _server.enqueue( json( 404, STATUS_ERROR ) );

        final CountResponse response = _transport.doGet( _server.url( "/duplicates" ).toString( ), new HashMap<>( ), new HashMap<>( ),
                CountResponse.class, _mapper );

        assertNotNull( response, "a 404 is handed to the caller as a response" );
        assertEquals( 404, response.getStatus( ).getHttpCode( ), "the error status must be kept" );
        assertEquals( "no identity", response.getStatus( ).getMessage( ), "the error message must be kept" );
    }

    @Test
    public void testErrorResponseConvertedToTheExpectedDto( ) throws Exception
    {
        _server.enqueue( json( 400, ERROR_UNREADABLE_AS_DTO ) );

        final ResponseDto response = _transport.doPutJSON( _server.url( "/lock" ).toString( ), new HashMap<>( ), new HashMap<>( ), Map.of( ),
                CountResponse.class, _mapper );

        assertInstanceOf( CountResponse.class, response, "the error must be converted into the expected DTO" );
        assertEquals( 404, response.getStatus( ).getHttpCode( ), "the converted DTO must carry the status of the error" );
    }

    @Test
    public void testErrorListConvertedToTheExpectedDtos( ) throws Exception
    {
        _server.enqueue( json( 400, "[" + ERROR_UNREADABLE_AS_DTO + "," + ERROR_UNREADABLE_AS_DTO + "]" ) );

        final List<CountResponse> responses = _transport.doPostJSONforList( _server.url( "/search" ).toString( ), new HashMap<>( ), new HashMap<>( ),
                Map.of( ), CountResponse.class, _mapper );

        assertEquals( 2, responses.size( ), "each error of the list must become one DTO" );
        responses.forEach( r -> assertEquals( 404, r.getStatus( ).getHttpCode( ), "each DTO must carry the status of its error" ) );
    }

    @Test
    public void testSingleErrorForAListConvertedToOneDto( ) throws Exception
    {
        _server.enqueue( json( 400, ERROR_UNREADABLE_AS_DTO ) );

        final List<CountResponse> responses = _transport.doPostJSONforList( _server.url( "/search" ).toString( ), new HashMap<>( ), new HashMap<>( ),
                Map.of( ), CountResponse.class, _mapper );

        assertEquals( 1, responses.size( ), "a single error must become a list of one DTO" );
        assertEquals( 404, responses.get( 0 ).getStatus( ).getHttpCode( ), "the DTO must carry the status of the error" );
    }

    @Test
    public void testServerErrorThrowsIdentityStoreException( )
    {
        _server.enqueue( json( 500, STATUS_ERROR ) );

        assertThrows( IdentityStoreException.class, ( ) -> _transport.doGet( _server.url( "/rules" ).toString( ), new HashMap<>( ), new HashMap<>( ),
                CountResponse.class, _mapper ), "a 5xx must be reported as an IdentityStoreException" );
    }
}
