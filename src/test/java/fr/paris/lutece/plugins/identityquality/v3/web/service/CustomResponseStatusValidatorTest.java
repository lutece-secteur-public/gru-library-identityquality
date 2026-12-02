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
package fr.paris.lutece.plugins.identityquality.v3.web.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests of {@link CustomResponseStatusValidator}: every status below 500 is handed to the caller, the server errors are refused.
 */
public class CustomResponseStatusValidatorTest
{
    @Test
    public void testStatusBelow500AreValid( )
    {
        final CustomResponseStatusValidator validator = CustomResponseStatusValidator.getInstance( );
        assertTrue( validator.validate( 200 ), "200 must be accepted" );
        assertTrue( validator.validate( 400 ), "400 must be accepted: the body carries the error status" );
        assertTrue( validator.validate( 404 ), "404 must be accepted: the body carries the error status" );
        assertTrue( validator.validate( 499 ), "499 must be accepted" );
    }

    @Test
    public void testServerErrorsAreRefused( )
    {
        final CustomResponseStatusValidator validator = CustomResponseStatusValidator.getInstance( );
        assertFalse( validator.validate( 500 ), "500 must be refused" );
        assertFalse( validator.validate( 503 ), "503 must be refused" );
    }

    @Test
    public void testSingleInstance( )
    {
        assertSame( CustomResponseStatusValidator.getInstance( ), CustomResponseStatusValidator.getInstance( ), "getInstance must return one instance" );
    }
}
